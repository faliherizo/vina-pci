package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;

/** Retrait d'un avis d'arrêt planifié (ST-41, règle 6) : le bandeau disparaît aussitôt. */
public record RetirerAvisArretCommande(AvisArretId avis) {
}
