package ca.vinaitsolution.pci.patient.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Objects;

/** Dossiers réunis sous un dossier par les fusions actives (vue consolidée, ST-38 b). */
public record ListerDossiersReunisRequete(LocataireId locataire, PatientId patient) {

    public ListerDossiersReunisRequete {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(patient, "patient");
    }
}
