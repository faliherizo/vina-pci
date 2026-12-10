package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.soutien.application.commande.ChangerStatutBilletCommande;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;

/** Résolution ou fermeture par l'éditeur (ST-68, CA-5) ; tout autre statut visé est refusé sur le champ {@code statut}. */
public class ChangerStatutBilletGestionnaire {

    static final String STATUT_INVALIDE = "soutien.statut-invalide";

    private final BilletsPlateforme billets;
    private final OutilsSoutienGestionnaire outils;

    public ChangerStatutBilletGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        this.billets = billets;
        this.outils = outils;
    }

    public void traiter(ChangerStatutBilletCommande commande) {
        boolean resoudre = StatutBillet.RESOLU.name().equals(commande.statut());
        if (!resoudre && !StatutBillet.FERME.name().equals(commande.statut())) {
            throw ValidationEchouee.surLeChamp("statut", STATUT_INVALIDE);
        }
        Billet billet = billets.charger(commande.billet()).orElseThrow(BilletIntrouvable::new);
        billets.enregistrer(resoudre ? billet.resoudre(outils.maintenant()) : billet.fermer(outils.maintenant()));
    }
}
