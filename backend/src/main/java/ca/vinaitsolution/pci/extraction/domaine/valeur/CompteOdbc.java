package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.util.Objects;

/** Compte ODBC à créer (ST-74) : nom de connexion, libellé donné par le pilote et personne qui le crée. */
public record CompteOdbc(NomCompteOdbc nom, LibelleCle libelle, Acteur creePar) {

    public CompteOdbc {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(creePar, "creePar");
    }
}
