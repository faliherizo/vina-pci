package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Objects;
import java.util.Set;

/** État initial d'un cas sans décision et transitions permises (ST-02, règles 2 et 6) : au plus 100 transitions. */
public record ReglesWorkflow(ValeurRef etatInitial, Set<Transition> transitions) {

    static final int MAXIMUM = 100;

    public ReglesWorkflow {
        Objects.requireNonNull(etatInitial, "etatInitial");
        transitions = Set.copyOf(transitions);
        if (transitions.size() > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("transitions", Transition.INVALIDE);
        }
    }

    public boolean permet(ValeurRef depart, ValeurRef arrivee) {
        return transitions.stream().anyMatch(transition -> transition.depart().equals(depart) && transition.arrivee().equals(arrivee));
    }
}
