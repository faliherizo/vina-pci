package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Cas candidat produit par une évaluation satisfaite (ST-03, règle 9) : jamais confirmé ici, la décision humaine relève de ST-02.
 * Il porte le patient, l'installation du séjour s'il est connu, et la version appliquée au résultat.
 */
public record CasCandidat(CasId id, LocataireId locataire, Sujet sujet, Evaluation.Application origine, Instant detecteLe) {

    /** Patient et installation (absente pour un prélèvement hors séjour). */
    public record Sujet(PatientRef patient, Optional<InstallationRef> installation) {

        public Sujet {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(installation, "installation");
        }
    }

    public CasCandidat {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(sujet, "sujet");
        Objects.requireNonNull(origine, "origine");
        Objects.requireNonNull(detecteLe, "detecteLe");
    }
}
