package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;

/** Billet de la personne connectée en détail (ST-68, CA-3) ; celui d'une autre personne est introuvable. */
public class LireBilletDemandeurGestionnaire {

    private final BilletsDemandeurLecture lecture;
    private final Horloge horloge;

    public LireBilletDemandeurGestionnaire(BilletsDemandeurLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    /** Détail unique dont le fil est borné à {@code Billet.MESSAGES_MAXIMUM} messages : aucune pagination n'y ajoute rien. */
    @ReferentielBorne
    public BilletVue traiter(LireBilletDemandeurRequete requete) {
        return lecture.lire(requete.locataire(), requete.demandeur(), requete.billet(), horloge.maintenant())
                .orElseThrow(BilletIntrouvable::new);
    }
}
