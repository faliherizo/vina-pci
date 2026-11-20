package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;

/** Une valeur d'axe et son taux (ST-16 b, règle 9) : numérateur, patients-jours, multiplicateur. */
public record LigneVentilee(String cle, Taux taux) {

    public LigneVentilee {
        Objects.requireNonNull(cle, "cle");
        Objects.requireNonNull(taux, "taux");
    }
}
