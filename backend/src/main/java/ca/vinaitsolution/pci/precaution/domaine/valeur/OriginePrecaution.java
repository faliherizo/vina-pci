package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Origine d'une précaution reprise du système maison (ST-54, réponse D-99) : notes complémentaires et prélèvement d'origine (date et
 * résultat tel que l'écrit le système maison). Donnée historique consultée, qu'aucune règle ne lit ; aucune valeur dans un
 * {@code toString()}.
 */
public record OriginePrecaution(Optional<String> notes, Optional<LocalDate> prelevementLe, Optional<String> resultat) {

    public OriginePrecaution {
        Objects.requireNonNull(notes, "notes");
        Objects.requireNonNull(prelevementLe, "prelevementLe");
        Objects.requireNonNull(resultat, "resultat");
    }

    /** Vrai si aucune donnée d'origine n'est connue : rien à conserver. */
    public boolean estVide() {
        return notes.isEmpty() && prelevementLe.isEmpty() && resultat.isEmpty();
    }

    @Override
    public String toString() {
        return "OriginePrecaution[***]";
    }
}
