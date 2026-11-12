package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public record DefinirReglesWorkflowCommande(LocataireId locataire, Optional<UUID> etatInitial, List<TransitionSaisie> transitions) {

    /** Transition saisie : identifiants de deux valeurs du catalogue des états. */
    public record TransitionSaisie(UUID depart, UUID arrivee) {
    }

    public DefinirReglesWorkflowCommande {
        transitions = List.copyOf(transitions);
    }
}
