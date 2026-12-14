package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.depot.PatientDepot;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientVueMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Identités des patients d'un export nominatif (ST-08), bornées ; triées par nom après déchiffrement (ADR 0040). */
@Repository
public class IdentitesPatientsAdaptateur implements IdentitesPatients {

    /** Ordre d'export stable : nom normalisé, prénom normalisé, identifiant. */
    private static final Comparator<IdentiteVue> ORDRE = Comparator
            .comparing((IdentiteVue identite) -> NomPatient.normaliser(identite.nom()))
            .thenComparing(identite -> NomPatient.normaliser(identite.prenom()))
            .thenComparing(IdentiteVue::id);

    private final PatientDepot patients;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public IdentitesPatientsAdaptateur(PatientDepot patients, PorteeLocataire portee, ChiffrementNoms noms) {
        this.patients = patients;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional(readOnly = true)
    public List<IdentiteVue> identites(LocataireId locataire, Set<String> demandes) {
        portee.appliquer(locataire);
        if (demandes.isEmpty()) {
            return List.of();
        }
        List<UUID> ids = demandes.stream().map(UUID::fromString).limit(BORNE).toList();
        return patients.findByLocataireIdAndIdInOrderByIdAsc(locataire.valeur(), ids, Limit.of(BORNE)).stream()
                .map(ligne -> identite(ligne, locataire)).sorted(ORDRE).toList();
    }

    private IdentiteVue identite(PatientJpa ligne, LocataireId locataire) {
        NomPatient nom = PatientVueMappeur.nom(ligne, locataire, noms);
        return new IdentiteVue(ligne.id(), nom.nom(), nom.prenom(), ligne.dateNaissance());
    }
}
