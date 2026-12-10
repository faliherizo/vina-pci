package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

public record RepondreEditeurCommande(BilletId billet, String texte, boolean attendreDemandeur) {

    @Override
    public String toString() {
        return "RepondreEditeurCommande[" + billet + "]";
    }
}
