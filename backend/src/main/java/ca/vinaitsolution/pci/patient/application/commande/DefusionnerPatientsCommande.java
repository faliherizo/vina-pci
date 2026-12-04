package ca.vinaitsolution.pci.patient.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Objects;

/** Défusion par le pilote d'une fusion touchant ce patient (survivant ou absorbé), avec un motif (ST-38). */
public record DefusionnerPatientsCommande(LocataireId locataire, Cible cible, Acteur acteur, MotifDefusion motif) {

    /** Fusion visée, désignée depuis la fiche d'un des deux dossiers. */
    public record Cible(PatientId patient, FusionId fusion) {

        public Cible {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(fusion, "fusion");
        }
    }

    public DefusionnerPatientsCommande {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(cible, "cible");
        Objects.requireNonNull(acteur, "acteur");
        Objects.requireNonNull(motif, "motif");
    }
}
