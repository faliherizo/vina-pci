package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Objects;

/** Passage autorisé d'un état à un autre, tous deux valeurs du catalogue des états désigné par le tenant (règle 6). */
public record Transition(ValeurRef depart, ValeurRef arrivee) {

    static final String INVALIDE = "surveillance.workflow.transitions-invalides";

    public Transition {
        Objects.requireNonNull(depart, "depart");
        Objects.requireNonNull(arrivee, "arrivee");
        if (depart.equals(arrivee)) {
            throw ValidationEchouee.surLeChamp("transitions", INVALIDE);
        }
    }
}
