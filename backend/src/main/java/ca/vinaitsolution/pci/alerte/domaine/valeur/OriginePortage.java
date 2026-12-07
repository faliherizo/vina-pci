package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Origine d'un portage repris du système maison (ST-54, réponse D-99) : notes complémentaires et prélèvement d'origine (date et
 * résultat tel que l'écrit le système maison). Donnée historique consultée, qu'aucune règle ne lit ; aucune valeur dans un
 * {@code toString()}.
 */
public record OriginePortage(Optional<String> notes, Optional<LocalDate> prelevementLe, Optional<String> resultat) {

    public static final OriginePortage AUCUNE = new OriginePortage(Optional.empty(), Optional.empty(), Optional.empty());

    public OriginePortage {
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
        return "OriginePortage[***]";
    }
}
