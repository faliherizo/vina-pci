package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

public record ReclasserBilletCommande(BilletId billet, String priorite) {
}
