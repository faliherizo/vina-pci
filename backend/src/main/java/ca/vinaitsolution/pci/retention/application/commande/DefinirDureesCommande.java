package ca.vinaitsolution.pci.retention.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Map;

/** Durées en jours par catégorie ; une catégorie absente n'a pas de durée (jamais purgée). */
public record DefinirDureesCommande(LocataireId locataire, Map<String, Integer> durees, Acteur auteur) {
}
