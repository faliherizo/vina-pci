package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

/** Consultation d'une capture par le soutien de l'éditeur : une commande, parce qu'elle est consignée (ST-68, CA-6). */
public record ConsulterCaptureCommande(BilletId billet, Acteur operateur) {
}
