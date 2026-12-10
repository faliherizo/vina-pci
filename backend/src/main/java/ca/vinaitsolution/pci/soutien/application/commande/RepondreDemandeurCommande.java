package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

public record RepondreDemandeurCommande(LocataireId locataire, Acteur demandeur, BilletId billet, String texte) {

    @Override
    public String toString() {
        return "RepondreDemandeurCommande[" + billet + "]";
    }
}
