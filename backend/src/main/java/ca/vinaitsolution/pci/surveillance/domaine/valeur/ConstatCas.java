package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Ce que le cas affirme : programme, installation (absente pour un prélèvement hors séjour) et date de début (date du
 * prélèvement pour un cas détecté, date saisie pour un cas déclaré). L'acquisition et le séjour sont fixés à la création du cas
 * (ADR 0025, ADR 0027) et ne changent plus.
 */
public record ConstatCas(ValeurRef programme, Optional<InstallationRef> installation, LocalDate debut, AcquisitionCas acquisition,
                         Optional<SejourRef> sejour) {

    public ConstatCas {
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(acquisition, "acquisition");
        Objects.requireNonNull(sejour, "sejour");
    }

    /** Constat sans séjour connu (cas antérieur à ST-16 b, ou prélèvement hors séjour). */
    public ConstatCas(ValeurRef programme, Optional<InstallationRef> installation, LocalDate debut, AcquisitionCas acquisition) {
        this(programme, installation, debut, acquisition, Optional.empty());
    }

    /** Constat saisi : acquisition encore indéterminée et séjour inconnu (fixés à la création du cas). */
    public ConstatCas(ValeurRef programme, Optional<InstallationRef> installation, LocalDate debut) {
        this(programme, installation, debut, AcquisitionCas.INDETERMINEE);
    }

    /** Fixe le rattachement établi à la création : acquisition et séjour. */
    public ConstatCas rattache(AcquisitionCas nouvelle, Optional<SejourRef> sejourDuCas) {
        return new ConstatCas(programme, installation, debut, nouvelle, sejourDuCas);
    }

    /** Correction qui garde le rattachement du constat d'origine. */
    public ConstatCas rattacheComme(ConstatCas origine) {
        return rattache(origine.acquisition(), origine.sejour());
    }
}
