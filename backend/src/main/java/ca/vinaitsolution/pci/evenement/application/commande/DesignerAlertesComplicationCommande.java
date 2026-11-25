package ca.vinaitsolution.pci.evenement.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Formulaires dont la saisie déclenche une alerte de complication ; la liste remplace la désignation précédente (ST-23, règle 1). */
public record DesignerAlertesComplicationCommande(LocataireId locataire, List<UUID> formulaires, Acteur auteur) {

    public DesignerAlertesComplicationCommande {
        Objects.requireNonNull(locataire, "locataire");
        formulaires = List.copyOf(formulaires);
        Objects.requireNonNull(auteur, "auteur");
    }
}
