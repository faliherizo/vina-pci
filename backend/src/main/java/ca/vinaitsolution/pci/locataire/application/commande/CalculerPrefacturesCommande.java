package ca.vinaitsolution.pci.locataire.application.commande;

/** Calcul des préfactures d'une période {@code AAAA-MM} (MT-10 c, règle 3). */
public record CalculerPrefacturesCommande(String periode) {
}
