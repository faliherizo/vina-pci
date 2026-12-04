package ca.vinaitsolution.pci.patient.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Objects;

/** Fusion reçue d'un système source (ADT A40) : l'absorbé est rattaché au survivant (ST-38, ADR 0041). */
public record FusionnerPatientsCommande(LocataireId locataire, PatientId survivant, PatientId absorbe, OrigineFusion origine) {

    public FusionnerPatientsCommande {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(survivant, "survivant");
        Objects.requireNonNull(absorbe, "absorbe");
        Objects.requireNonNull(origine, "origine");
    }
}
