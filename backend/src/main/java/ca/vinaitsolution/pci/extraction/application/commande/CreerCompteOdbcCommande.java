package ca.vinaitsolution.pci.extraction.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Création d'un compte ODBC du tenant par le pilote (ST-74) : libellé obligatoire (1 à 80 caractères). */
public record CreerCompteOdbcCommande(LocataireId locataire, Optional<String> libelle, Acteur auteur) {
}
