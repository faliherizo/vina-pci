package ca.vinaitsolution.pci.evenement.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * Événement de la fiche patient (MT-06 b, règle 4) : saisi avec un formulaire publié et sa version, dans une installation, à un
 * moment ; valeurs déjà contrôlées (texte normalisé par code de champ) ; immuable, signé par qui l'a saisi.
 */
public record EvenementPatient(EvenementId id, LocataireId locataire, Contexte contexte, Map<String, String> valeurs, Signature declaration) {

    /** Patient, formulaire et version, installation, moment de l'événement. */
    public record Contexte(PatientRef patient, FormulaireRef formulaire, InstallationRef installation, LocalDateTime moment) {

        public Contexte {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(formulaire, "formulaire");
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(moment, "moment");
        }
    }

    public EvenementPatient {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(contexte, "contexte");
        valeurs = Map.copyOf(valeurs);
        Objects.requireNonNull(declaration, "declaration");
    }
}
