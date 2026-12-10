package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.soutien.application.commande.RepondreEditeurCommande;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;

/** Réponse du soutien de l'éditeur (ST-68, CA-5) : la première vaut prise en charge. */
public class RepondreEditeurGestionnaire {

    private final BilletsPlateforme billets;
    private final OutilsSoutienGestionnaire outils;

    public RepondreEditeurGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        this.billets = billets;
        this.outils = outils;
    }

    public void traiter(RepondreEditeurCommande commande) {
        Billet billet = billets.charger(commande.billet()).orElseThrow(BilletIntrouvable::new);
        billets.enregistrer(billet.repondreEditeur(outils.message(Auteur.EDITEUR, commande.texte()), commande.attendreDemandeur()));
    }
}
