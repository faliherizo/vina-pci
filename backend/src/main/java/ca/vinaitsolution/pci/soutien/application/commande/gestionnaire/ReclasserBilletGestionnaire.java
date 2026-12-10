package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.soutien.application.commande.ReclasserBilletCommande;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.validator.SaisieBilletValidator;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;

/** Reclassement par l'éditeur (ST-68, CA-5) : échéances recalculées depuis la création du billet (annexe 5). */
public class ReclasserBilletGestionnaire {

    private final BilletsPlateforme billets;
    private final OutilsSoutienGestionnaire outils;

    public ReclasserBilletGestionnaire(BilletsPlateforme billets, OutilsSoutienGestionnaire outils) {
        this.billets = billets;
        this.outils = outils;
    }

    public void traiter(ReclasserBilletCommande commande) {
        Priorite priorite = SaisieBilletValidator.priorite(commande.priorite());
        Billet billet = billets.charger(commande.billet()).orElseThrow(BilletIntrouvable::new);
        billets.enregistrer(billet.reclasser(priorite, outils.echeances(priorite, billet.signalement().creeLe())));
    }
}
