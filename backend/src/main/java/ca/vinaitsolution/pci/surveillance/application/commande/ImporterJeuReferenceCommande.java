package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

/** Importe en brouillons les définitions nouvelles ou modifiées du jeu de référence (ST-31, R-4). */
public record ImporterJeuReferenceCommande(LocataireId locataire) {

    public ImporterJeuReferenceCommande {
        Objects.requireNonNull(locataire, "locataire");
    }
}
