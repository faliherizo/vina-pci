package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Champs de décès d'un message ADT (ST-34, addenda 03 C-66) : date du décès (PID-29), indicateur (PID-30 = Y), disposition de sortie
 * (PV1-36, code du système source, jamais traduit ici) et cause (PDA-1). Le module mortalite décide s'il y a décès. La cause,
 * renseignement de santé, n'apparaît dans aucune trace.
 */
public record DecesTransmis(Optional<LocalDate> date, boolean estIndique, Optional<String> disposition, Optional<String> cause) {

    public static final DecesTransmis VIDE = new DecesTransmis(Optional.empty(), false, Optional.empty(), Optional.empty());

    public DecesTransmis {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(disposition, "disposition");
        Objects.requireNonNull(cause, "cause");
    }

    /** Aucun champ qui puisse désigner un décès : la cause seule (PDA sans date, indicateur ni disposition) ne suffit pas. */
    public boolean estVide() {
        return date.isEmpty() && !estIndique && disposition.isEmpty();
    }

    @Override
    public String toString() {
        return "DecesTransmis[indique=" + estIndique + ", disposition=" + disposition.orElse("") + ", cause=***]";
    }
}
