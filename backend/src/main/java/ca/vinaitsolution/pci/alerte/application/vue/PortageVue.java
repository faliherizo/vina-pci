package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * Portage d'un patient ; {@code levee} vide : actif depuis son début ; {@code patientId} : dossier d'origine (ST-38 b) ;
 * {@code origine} : notes et prélèvement d'origine d'un portage repris du système maison (ST-54).
 */
public record PortageVue(UUID id, UUID patientId, UUID agentId, LocalDate debut, Optional<UUID> casId, Declaration declaration,
                         Optional<Levee> levee, Optional<Origine> origine) {

    public record Declaration(String auteur, Instant le) {
    }

    public record Levee(LocalDate fin, UUID motifId, String auteur) {
    }

    /** Notes complémentaires et prélèvement d'origine (date, résultat) d'un portage repris ; aucune valeur dans un toString(). */
    public record Origine(Optional<String> notes, Optional<LocalDate> prelevementLe, Optional<String> resultat) {

        @Override
        public String toString() {
            return "Origine[***]";
        }
    }
}
