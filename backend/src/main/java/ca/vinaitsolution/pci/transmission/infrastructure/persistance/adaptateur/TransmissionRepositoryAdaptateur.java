package ca.vinaitsolution.pci.transmission.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.transmission.application.critere.CriteresFileTransmissions;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;
import ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot.TransmissionDepot;
import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.TransmissionJpa;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Boîte d'envoi des transmissions sur Spring Data JPA (ADR 0009) : lot échu verrouillé, lecture paginée ; tenant appliqué (RLS). */
@Repository
public class TransmissionRepositoryAdaptateur implements TransmissionRepository, TransmissionLecture {

    private static final String NATURE = "nature";

    private final TransmissionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public TransmissionRepositoryAdaptateur(TransmissionDepot depot, EntityManager entites, PorteeLocataire portee, JsonMapper json) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional
    public void ajouter(Transmission transmission) {
        portee.appliquer(transmission.identite().locataire());
        entites.persist(jpa(transmission));
    }

    @Override
    @Transactional
    public List<Transmission> aDistribuer(LocataireId locataire, Instant maintenant, int limite) {
        portee.appliquer(locataire);
        return depot.echues(locataire.valeur(), maintenant, Limit.of(limite)).stream().map(this::domaine).toList();
    }

    @Override
    @Transactional
    public List<Transmission> aSaisir(LocataireId locataire, int limite) {
        portee.appliquer(locataire);
        return depot.anciennesDuStatut(locataire.valeur(), StatutTransmission.A_SAISIR.name(), PageRequest.of(0, limite)).stream()
                .map(this::domaine).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Transmission> charger(LocataireId locataire, TransmissionId id) {
        portee.appliquer(locataire);
        return depot.findById(new TransmissionJpa.Cle(locataire.valeur(), id.valeur())).map(this::domaine);
    }

    @Override
    @Transactional
    public void mettreAJour(Transmission transmission) {
        portee.appliquer(transmission.identite().locataire());
        entites.merge(jpa(transmission));
    }

    @Override
    @Transactional
    public boolean mettreAJourSiEncore(Transmission transmission, StatutTransmission lu) {
        portee.appliquer(transmission.identite().locataire());
        TransmissionJpa jpa = jpa(transmission);
        return depot.remplacerSuiviSiEncore(jpa.cle().locataireId(), jpa.cle().id(), jpa.suivi(), lu.name()) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransmissionVue> lister(LocataireId locataire, CriteresFileTransmissions criteres, Pagination pagination) {
        portee.appliquer(locataire);
        PageRequest demande = PageRequest.of(pagination.page() - 1, pagination.taille());
        org.springframework.data.domain.Page<TransmissionJpa> page = recentes(locataire.valeur(), criteres, demande);
        return new Page<>(page.getContent().stream().map(this::vue).toList(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    /** Une requête par combinaison de filtres : chacune garde l'usage de l'index (tenant, statut, préparation). */
    private org.springframework.data.domain.Page<TransmissionJpa> recentes(UUID locataire, CriteresFileTransmissions criteres, PageRequest demande) {
        Optional<String> statut = criteres.statut().map(Enum::name);
        return criteres.destination().map(Enum::name)
                .map(destination -> statut.map(filtre -> depot.recentesDuStatutVers(locataire, filtre, destination, demande))
                        .orElseGet(() -> depot.recentesVers(locataire, destination, demande)))
                .orElseGet(() -> statut.map(filtre -> depot.recentesDuStatut(locataire, filtre, demande))
                        .orElseGet(() -> depot.recentes(locataire, demande)));
    }

    private TransmissionJpa jpa(Transmission transmission) {
        Transmission.Identite identite = transmission.identite();
        Transmission.Suivi suivi = transmission.suivi();
        return new TransmissionJpa(new TransmissionJpa.Cle(identite.locataire().valeur(), identite.id().valeur()),
                new TransmissionJpa.Contenu(identite.destination().name(), ecrire(identite.charge()), identite.prepareeLe()),
                new TransmissionJpa.Suivi(suivi.statut().name(), suivi.tentatives(), suivi.prochainEssai(), suivi.motif().orElse(null),
                        suivi.transmiseLe().orElse(null), suivi.saisiePar().map(Acteur::sujet).orElse(null)));
    }

    private Transmission domaine(TransmissionJpa jpa) {
        TransmissionJpa.Contenu contenu = jpa.contenu();
        TransmissionJpa.Suivi suivi = jpa.suivi();
        return new Transmission(new Transmission.Identite(new TransmissionId(jpa.cle().id()), new LocataireId(jpa.cle().locataireId()),
                DestinationTransmission.valueOf(contenu.destination()), lire(contenu.charge()), contenu.prepareeLe()),
                new Transmission.Suivi(StatutTransmission.valueOf(suivi.statut()), suivi.tentatives(), suivi.prochainEssai(),
                        Optional.ofNullable(suivi.motif()), Optional.ofNullable(suivi.transmiseLe()),
                        Optional.ofNullable(suivi.saisiePar()).map(Acteur::new)));
    }

    private TransmissionVue vue(TransmissionJpa jpa) {
        TransmissionJpa.Suivi suivi = jpa.suivi();
        Charge charge = lire(jpa.contenu().charge());
        return new TransmissionVue(jpa.cle().id(), jpa.contenu().destination(), new TransmissionVue.Objet(charge.nature().name(), charge.objet(), charge.patient()),
                new TransmissionVue.Etat(suivi.statut(), suivi.tentatives(), suivi.prochainEssai(), Optional.ofNullable(suivi.motif())),
                jpa.contenu().prepareeLe());
    }

    /** Charge en JSON, avec sa nature (ST-28) ; une charge de décision de cas garde sa forme d'avant ST-28. */
    private String ecrire(Charge charge) {
        ObjectNode noeud = json.valueToTree(charge);
        noeud.put(NATURE, charge.nature().name());
        return json.writeValueAsString(noeud);
    }

    /** Sans nature : décision de cas, préparée avant ST-28. */
    private Charge lire(String texte) {
        ObjectNode noeud = (ObjectNode) json.readTree(texte);
        String nature = noeud.path(NATURE).asString(Charge.Nature.CAS.name());
        noeud.remove(NATURE);
        return Charge.Nature.PORTAGE.name().equals(nature) ? json.treeToValue(noeud, ChargePortage.class)
                : json.treeToValue(noeud, ChargeTransmission.class);
    }
}
