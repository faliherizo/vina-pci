package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.critere.CriteresFileTransmissions;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Boîte d'envoi et déclencheur en mémoire, même contrat que les adaptateurs JPA. */
public final class TransmissionMemoire implements TransmissionRepository, TransmissionLecture, DesignationRepository {

    private final Map<TransmissionId, Transmission> transmissions = new LinkedHashMap<>();
    private final Map<LocataireId, Designation> designations = new HashMap<>();

    @Override
    public void ajouter(Transmission transmission) {
        transmissions.put(transmission.identite().id(), copie(transmission));
    }

    @Override
    public List<Transmission> aDistribuer(LocataireId locataire, Instant maintenant, int limite) {
        return transmissions.values().stream().filter(t -> t.identite().locataire().equals(locataire))
                .filter(t -> t.suivi().statut() == StatutTransmission.EN_ATTENTE && !t.suivi().prochainEssai().isAfter(maintenant))
                .sorted(Comparator.comparing((Transmission t) -> t.identite().prepareeLe())).limit(limite).map(TransmissionMemoire::copie).toList();
    }

    @Override
    public List<Transmission> aSaisir(LocataireId locataire, int limite) {
        return transmissions.values().stream().filter(t -> t.identite().locataire().equals(locataire))
                .filter(t -> t.suivi().statut() == StatutTransmission.A_SAISIR)
                .sorted(Comparator.comparing((Transmission t) -> t.identite().prepareeLe())).limit(limite).map(TransmissionMemoire::copie).toList();
    }

    @Override
    public Optional<Transmission> charger(LocataireId locataire, TransmissionId id) {
        return Optional.ofNullable(transmissions.get(id)).filter(t -> t.identite().locataire().equals(locataire)).map(TransmissionMemoire::copie);
    }

    @Override
    public void mettreAJour(Transmission transmission) {
        transmissions.put(transmission.identite().id(), copie(transmission));
    }

    @Override
    public boolean mettreAJourSiEncore(Transmission transmission, StatutTransmission lu) {
        Transmission actuelle = transmissions.get(transmission.identite().id());
        if (actuelle == null || actuelle.suivi().statut() != lu) {
            return false;
        }
        mettreAJour(transmission);
        return true;
    }

    @Override
    public Page<TransmissionVue> lister(LocataireId locataire, CriteresFileTransmissions criteres, Pagination pagination) {
        List<TransmissionVue> du = transmissions.values().stream().filter(t -> t.identite().locataire().equals(locataire))
                .filter(t -> criteres.statut().map(filtre -> filtre == t.suivi().statut()).orElse(true))
                .filter(t -> criteres.destination().map(filtre -> filtre == t.identite().destination()).orElse(true))
                .sorted(Comparator.comparing((Transmission t) -> t.identite().prepareeLe()).reversed()).map(t -> new TransmissionVue(
                        t.identite().id().valeur(), t.identite().destination().name(),
                        new TransmissionVue.Objet(t.identite().charge().nature().name(), t.identite().charge().objet(),
                                t.identite().charge().patient()),
                        new TransmissionVue.Etat(t.suivi().statut().name(), t.suivi().tentatives(), t.suivi().prochainEssai(), t.suivi().motif()),
                        t.identite().prepareeLe())).toList();
        return new Page<>(du.stream().skip(pagination.decalage()).limit(pagination.taille()).toList(), pagination.page(), pagination.taille(),
                du.size());
    }

    @Override
    public Designation charger(LocataireId locataire) {
        return designations.getOrDefault(locataire, Designation.aucune(locataire));
    }

    @Override
    public void enregistrer(Designation designation) {
        designations.put(designation.locataire(), designation);
    }

    private static Transmission copie(Transmission transmission) {
        return new Transmission(transmission.identite(), transmission.suivi());
    }
}
