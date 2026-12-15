package ca.vinaitsolution.pci.extraction.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Rattachement d'une identité Entra ID comme compte ODBC du tenant par le pilote (ST-77, CA-1) : identité et libellé obligatoires. */
public record RattacherIdentiteEntraCommande(LocataireId locataire, Optional<String> identite, Optional<String> libelle, Acteur auteur) {
}
