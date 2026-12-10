package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.requete.LireSyntheseBilletsRequete;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;

/** Synthèse de la file (ST-68, CA-4) : ouverts par priorité, en retard maintenant. */
public class LireSyntheseBilletsGestionnaire {

    private final BilletsPlateformeLecture lecture;
    private final Horloge horloge;

    public LireSyntheseBilletsGestionnaire(BilletsPlateformeLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    /** Quatre compteurs et un total : rien à paginer. */
    @ReferentielBorne
    public SyntheseBilletsVue traiter(LireSyntheseBilletsRequete requete) {
        return lecture.synthese(horloge.maintenant());
    }
}
