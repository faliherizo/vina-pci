package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;

import java.util.UUID;

/** Billet en détail pour le soutien de l'éditeur (ST-68, CA-4), avec le code de son tenant. */
public class LireBilletPlateformeGestionnaire {

    private final BilletsPlateformeLecture lecture;
    private final LocataireLecture registre;
    private final Horloge horloge;

    public LireBilletPlateformeGestionnaire(BilletsPlateformeLecture lecture, LocataireLecture registre, Horloge horloge) {
        this.lecture = lecture;
        this.registre = registre;
        this.horloge = horloge;
    }

    /** Détail unique dont le fil est borné à {@code Billet.MESSAGES_MAXIMUM} messages : aucune pagination n'y ajoute rien. */
    @ReferentielBorne
    public BilletVue traiter(LireBilletPlateformeRequete requete) {
        BilletVue billet = lecture.lire(requete.billet(), horloge.maintenant()).orElseThrow(BilletIntrouvable::new);
        UUID locataire = billet.resume().locataireId();
        return billet.avecCode(registre.parIdentifiant(new LocataireId(locataire)).map(LocataireVue::code)
                .orElse(locataire.toString()));
    }
}
