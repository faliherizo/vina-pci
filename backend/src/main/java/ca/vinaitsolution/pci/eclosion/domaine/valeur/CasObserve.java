package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Cas de surveillance vu par le module : programme, installation (absente hors séjour) et date de début. */
public record CasObserve(CasRef cas, ValeurRef programme, Optional<InstallationRef> installation, LocalDate debut) {

    public CasObserve {
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
    }
}
