package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Ce que le cas affirme : programme, installation (absente pour un prélèvement hors séjour) et date de début (date du
 * prélèvement pour un cas détecté, date saisie pour un cas déclaré).
 */
public record ConstatCas(ValeurRef programme, Optional<InstallationRef> installation, LocalDate debut) {

    public ConstatCas {
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
    }
}
