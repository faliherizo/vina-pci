package ca.vinaitsolution.pci.surveillance.domaine.politique;

import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Acquisition d'un cas (ST-17, règle 4, ADR 0025) : nosocomiale si le cas débute au moins seuil heures après l'admission du séjour en
 * cours, communautaire sinon ou sans séjour ; indéterminée tant que le tenant n'a pas fixé de seuil.
 */
public record PolitiqueAcquisition(Optional<Integer> seuilHeures) {

    public PolitiqueAcquisition {
        Objects.requireNonNull(seuilHeures, "seuilHeures");
    }

    public AcquisitionCas acquisition(Optional<LocalDateTime> admisLe, LocalDateTime debut) {
        if (seuilHeures.isEmpty()) {
            return AcquisitionCas.INDETERMINEE;
        }
        boolean nosocomiale = admisLe.filter(admission -> Duration.between(admission, debut).toHours() >= seuilHeures.get()).isPresent();
        return nosocomiale ? AcquisitionCas.NOSOCOMIALE : AcquisitionCas.COMMUNAUTAIRE;
    }
}
