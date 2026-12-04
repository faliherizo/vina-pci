package ca.vinaitsolution.pci.patient.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

/** Chiffre un lot de noms encore en clair du tenant (ST-39, ADR 0040) ; {@code taille} borne le lot. */
public record ChiffrerNomsEnClairCommande(LocataireId locataire, int taille) {

    public ChiffrerNomsEnClairCommande {
        Objects.requireNonNull(locataire, "locataire");
        if (taille < 1) {
            throw new IllegalArgumentException("taille");
        }
    }
}
