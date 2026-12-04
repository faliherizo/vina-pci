package ca.vinaitsolution.pci.locataire.domaine.valeur;

import java.util.Objects;

/** Ce que l'éditeur publie dans un avis d'arrêt (ST-41) : période, message bilingue, tenants visés. */
public record ContenuAvis(PeriodeArret periode, MessageAvis message, CibleAvis cible) {

    public ContenuAvis {
        Objects.requireNonNull(periode, "periode");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(cible, "cible");
    }
}
