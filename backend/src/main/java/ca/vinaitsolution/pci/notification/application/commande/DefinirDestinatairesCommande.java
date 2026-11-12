package ca.vinaitsolution.pci.notification.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Map;

public record DefinirDestinatairesCommande(LocataireId locataire, Map<String, List<String>> destinataires, Acteur auteur) {
}
