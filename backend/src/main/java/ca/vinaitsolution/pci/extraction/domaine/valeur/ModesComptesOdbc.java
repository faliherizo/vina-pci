package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Modes de compte ODBC offerts par l'installation (ST-77, CA-3) : donnée de configuration, jamais une condition sur le moteur. En
 * production sur Azure SQL, ENTRA seul ; ailleurs, MOT_DE_PASSE seul.
 */
public record ModesComptesOdbc(Set<ModeCompteOdbc> offerts) {

    public ModesComptesOdbc {
        Objects.requireNonNull(offerts, "offerts");
        if (offerts.isEmpty()) {
            throw new IllegalArgumentException("au moins un mode de compte ODBC doit être offert");
        }
        offerts = Set.copyOf(EnumSet.copyOf(offerts));
    }

    /** @throws ModeCompteOdbcNonOffert si l'installation n'offre pas ce mode */
    public void exiger(ModeCompteOdbc mode) {
        if (!offerts.contains(mode)) {
            throw new ModeCompteOdbcNonOffert();
        }
    }
}
