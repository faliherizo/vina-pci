package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Origine d'un portage ou d'une précaution repris du système maison (ST-54, réponse D-99) : notes complémentaires et prélèvement
 * d'origine (date et résultat tel que l'écrit le système maison), tous facultatifs. Données historiques consultées, jamais exploitées
 * par une règle ; aucune valeur n'apparaît dans un {@code toString()}.
 */
public record OrigineReprise(Optional<String> notes, Optional<Prelevement> prelevement) {

    public static final OrigineReprise AUCUNE = new OrigineReprise(Optional.empty(), Optional.empty());

    public OrigineReprise {
        Objects.requireNonNull(notes, "notes");
        Objects.requireNonNull(prelevement, "prelevement");
    }

    /** Prélèvement d'origine : date et résultat. */
    public record Prelevement(LocalDate le, String resultat) {

        public Prelevement {
            Objects.requireNonNull(le, "le");
            Objects.requireNonNull(resultat, "resultat");
        }

        @Override
        public String toString() {
            return "Prelevement[***]";
        }
    }

    @Override
    public String toString() {
        return "OrigineReprise[***]";
    }
}
