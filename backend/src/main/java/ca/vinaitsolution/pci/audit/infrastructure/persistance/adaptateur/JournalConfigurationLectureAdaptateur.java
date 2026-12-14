package ca.vinaitsolution.pci.audit.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.audit.application.critere.CriteresJournal;
import ca.vinaitsolution.pci.audit.application.port.JournalConfigurationLecture;
import ca.vinaitsolution.pci.audit.application.vue.EntreeJournalVue;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.EntreeJournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.EntreeJournalConfigurationJpa;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.mappeur.AuditPersistanceMappeur;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/** Lectures du journal (MT-05) : filtres, versions d'un objet, chaîne par rang ; jours convertis au fuseau de l'horloge. */
@Repository
public class JournalConfigurationLectureAdaptateur implements JournalConfigurationLecture {

    private static final String RANG = "cle.rang";
    private static final char ECHAPPEMENT = '\\';

    private final EntreeJournalConfigurationDepot depot;
    private final PorteeLocataire portee;
    private final AuditPersistanceMappeur mappeur;
    private final Clock horloge;

    public JournalConfigurationLectureAdaptateur(EntreeJournalConfigurationDepot depot, PorteeLocataire portee,
                                                 AuditPersistanceMappeur mappeur, Clock horloge) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
        this.horloge = horloge;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EntreeJournalVue> lister(LocataireId locataire, CriteresJournal criteres, Pagination pagination) {
        portee.appliquer(locataire);
        Specification<EntreeJournalConfigurationJpa> filtre = Specification.<EntreeJournalConfigurationJpa>where(
                        (racine, requete, cb) -> cb.equal(racine.get("cle").get("locataireId"), locataire.valeur()))
                .and(criteres.famille().map(JournalConfigurationLectureAdaptateur::famille).orElse(Specification.unrestricted()))
                .and(criteres.objet().map(objet -> egal("objet", objet)).orElse(Specification.unrestricted()))
                .and(criteres.acteur().map(acteur -> egal("acteur", acteur)).orElse(Specification.unrestricted()))
                .and(criteres.debut().map(debut -> depuis(debut(debut))).orElse(Specification.unrestricted()))
                .and(criteres.fin().map(fin -> avant(debut(fin.plusDays(1)))).orElse(Specification.unrestricted()));
        return page(depot.findAll(filtre, demande(pagination, Sort.by(Sort.Direction.DESC, RANG))), pagination);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EntreeJournalVue> versions(LocataireId locataire, String famille, String objet, Pagination pagination) {
        portee.appliquer(locataire);
        return page(depot.findByCleLocataireIdAndFamilleAndObjet(locataire.valeur(), famille, objet,
                demande(pagination, Sort.by(Sort.Direction.DESC, "version"))), pagination);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EntreeJournalVue> version(LocataireId locataire, String famille, String objet, int version) {
        portee.appliquer(locataire);
        return depot.findByCleLocataireIdAndFamilleAndObjetAndVersion(locataire.valeur(), famille, objet, version).map(mappeur::vue);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EntreeJournalVue> chaine(LocataireId locataire, Pagination pagination) {
        portee.appliquer(locataire);
        return page(depot.findByCleLocataireId(locataire.valeur(), demande(pagination, Sort.by(RANG))), pagination);
    }

    private Page<EntreeJournalVue> page(org.springframework.data.domain.Page<EntreeJournalConfigurationJpa> lues, Pagination pagination) {
        return new Page<>(lues.stream().map(mappeur::vue).toList(), pagination.page(), pagination.taille(), lues.getTotalElements());
    }

    private static PageRequest demande(Pagination pagination, Sort ordre) {
        return PageRequest.of(pagination.page() - 1, pagination.taille(), ordre);
    }

    private Instant debut(LocalDate jour) {
        return jour.atStartOfDay(horloge.getZone()).toInstant();
    }

    /** La famille elle-même et ses sous-familles ({@code famille.}…) ; les jokers de LIKE sont échappés. */
    private static Specification<EntreeJournalConfigurationJpa> famille(String famille) {
        String prefixe = famille.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + ".%";
        return (racine, requete, cb) -> cb.or(cb.equal(racine.get("famille"), famille),
                cb.like(racine.get("famille"), prefixe, ECHAPPEMENT));
    }

    private static Specification<EntreeJournalConfigurationJpa> egal(String attribut, String valeur) {
        return (racine, requete, cb) -> cb.equal(racine.get(attribut), valeur);
    }

    private static Specification<EntreeJournalConfigurationJpa> depuis(Instant instant) {
        return (racine, requete, cb) -> cb.greaterThanOrEqualTo(racine.get("horodatage"), instant);
    }

    private static Specification<EntreeJournalConfigurationJpa> avant(Instant instant) {
        return (racine, requete, cb) -> cb.lessThan(racine.get("horodatage"), instant);
    }
}
