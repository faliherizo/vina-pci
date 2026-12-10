package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.soutien.application.commande.ConsulterCaptureCommande;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureVue;
import ca.vinaitsolution.pci.soutien.domaine.exception.CaptureAbsente;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;

/** Capture d'un billet lue par le soutien de l'éditeur (ST-68, CA-6) : consignée, puis déchiffrée. */
public class ConsulterCaptureGestionnaire {

    private final CapturesPlateforme captures;
    private final ChiffrementCapture chiffrement;
    private final OutilsSoutienGestionnaire outils;

    public ConsulterCaptureGestionnaire(CapturesPlateforme captures, ChiffrementCapture chiffrement, OutilsSoutienGestionnaire outils) {
        this.captures = captures;
        this.chiffrement = chiffrement;
        this.outils = outils;
    }

    public CaptureVue traiter(ConsulterCaptureCommande commande) {
        CaptureStockeeVue stockee = captures.consulter(commande.billet(), commande.operateur(), outils.maintenant())
                .orElseThrow(CaptureAbsente::new);
        Capture capture = chiffrement.dechiffrer(stockee.locataire(), commande.billet(), stockee.capture());
        return new CaptureVue(capture.octets(), capture.type().media());
    }
}
