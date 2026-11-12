package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Faits d'un résultat soumis aux critères : valeurs du tenant, prélèvement, admission du séjour s'il est connu. */
public record FaitsResultat(ResultatRef resultat, ValeurRef specimen, Set<ValeurRef> organismes, LocalDateTime preleveLe,
                            Optional<LocalDateTime> admisLe) {

    public FaitsResultat {
        Objects.requireNonNull(resultat, "resultat");
        Objects.requireNonNull(specimen, "specimen");
        Objects.requireNonNull(preleveLe, "preleveLe");
        Objects.requireNonNull(admisLe, "admisLe");
        organismes = Set.copyOf(organismes);
    }
}
