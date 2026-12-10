package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.util.Objects;

/** État de traitement d'un billet : priorité, échéances qui en découlent, statut, jalons atteints. */
public record Suivi(Priorite priorite, Echeances echeances, StatutBillet statut, Jalons jalons) {

    public Suivi {
        Objects.requireNonNull(priorite, "priorite");
        Objects.requireNonNull(echeances, "echeances");
        Objects.requireNonNull(statut, "statut");
        Objects.requireNonNull(jalons, "jalons");
    }

    public Suivi avec(StatutBillet nouveau, Jalons atteints) {
        return new Suivi(priorite, echeances, nouveau, atteints);
    }
}
