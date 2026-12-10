package ca.vinaitsolution.pci.soutien.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.application.requete.LireCaptureDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureVue;
import ca.vinaitsolution.pci.soutien.domaine.exception.CaptureAbsente;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;

/** Capture de son propre billet, revue par le demandeur (ST-68, CA-3). */
public class LireCaptureDemandeurGestionnaire {

    private final CapturesLecture captures;
    private final ChiffrementCapture chiffrement;

    public LireCaptureDemandeurGestionnaire(CapturesLecture captures, ChiffrementCapture chiffrement) {
        this.captures = captures;
        this.chiffrement = chiffrement;
    }

    /** Une seule image d'au plus 3 Mio : rien à paginer. */
    @ReferentielBorne
    public CaptureVue traiter(LireCaptureDemandeurRequete requete) {
        CaptureStockeeVue stockee = captures.duDemandeur(requete.locataire(), requete.demandeur(), requete.billet())
                .orElseThrow(CaptureAbsente::new);
        Capture capture = chiffrement.dechiffrer(stockee.locataire(), requete.billet(), stockee.capture());
        return new CaptureVue(capture.octets(), capture.type().media());
    }
}
