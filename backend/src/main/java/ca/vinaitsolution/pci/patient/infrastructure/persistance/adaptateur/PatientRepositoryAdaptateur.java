package ca.vinaitsolution.pci.patient.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.exception.IdentifiantDejaAttribue;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur.PatientPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Écrit le patient et ses identifiants dans une transaction (ST-70 d, Spring Data JPA) ; l'unicité des valeurs est garantie par un
 * index de la base, sur les deux moteurs.
 */
@Repository
public class PatientRepositoryAdaptateur implements PatientRepository {

    /** Index d'unicité d'une valeur d'identifiant dans le tenant (voir les changelogs du module). */
    static final String INDEX_VALEUR_UNIQUE = "identifiant_patient_valeur_uk";

    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final ChiffrementNoms noms;

    public PatientRepositoryAdaptateur(EntityManager entites, PorteeLocataire portee, ChiffrementNoms noms) {
        this.entites = entites;
        this.portee = portee;
        this.noms = noms;
    }

    @Override
    @Transactional
    public void ajouter(Patient patient) {
        portee.appliquer(patient.locataire());
        entites.persist(PatientPersistanceMappeur.patient(patient, noms.proteger(patient.locataire(), patient.id(), patient.etatCivil().nom())));
        patient.identifiants().forEach(identifiant -> entites.persist(PatientPersistanceMappeur.identifiant(patient, identifiant)));
        try {
            entites.flush();
        } catch (RuntimeException erreur) {
            throw traduire(erreur);
        }
    }

    /** Seule la violation de l'index des valeurs uniques devient l'erreur métier ; toute autre erreur remonte intacte. */
    static RuntimeException traduire(RuntimeException erreur) {
        return ViolationUnicite.estEnCause(erreur) && nommeLIndexDesValeurs(erreur) ? new IdentifiantDejaAttribue() : erreur;
    }

    private static boolean nommeLIndexDesValeurs(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (String.valueOf(cause.getMessage()).contains(INDEX_VALEUR_UNIQUE)) {
                return true;
            }
        }
        return false;
    }
}
