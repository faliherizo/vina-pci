package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.soutien.application.commande.RepondreDemandeurCommande;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;

/** Réponse du demandeur dans le fil de son billet (ST-68, CA-3) ; le billet d'une autre personne est introuvable. */
public class RepondreDemandeurGestionnaire {

    private final BilletRepository billets;
    private final OutilsSoutienGestionnaire outils;

    public RepondreDemandeurGestionnaire(BilletRepository billets, OutilsSoutienGestionnaire outils) {
        this.billets = billets;
        this.outils = outils;
    }

    public void traiter(RepondreDemandeurCommande commande) {
        Billet billet = billets.charger(commande.locataire(), commande.billet())
                .filter(trouve -> trouve.signalement().demandeur().equals(commande.demandeur()))
                .orElseThrow(BilletIntrouvable::new);
        billets.enregistrer(billet.repondreDemandeur(outils.message(Auteur.DEMANDEUR, commande.texte())));
    }
}
