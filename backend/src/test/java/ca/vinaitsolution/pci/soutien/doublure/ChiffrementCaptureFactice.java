package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;

import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * Chiffrement factice : préfixe le tenant et le billet puis inverse les octets. Même contrat que l'adaptateur réel : une capture
 * relue hors de son tenant ou de son billet échoue ({@link IllegalStateException}).
 */
public class ChiffrementCaptureFactice implements ChiffrementCapture {

    private static final int LIAISON = Long.BYTES * 4;

    @Override
    public CaptureChiffree chiffrer(LocataireId locataire, BilletId billet, Capture capture) {
        byte[] octets = capture.octets();
        ByteBuffer tampon = ByteBuffer.allocate(LIAISON + octets.length).put(liaison(locataire, billet));
        for (int rang = octets.length - 1; rang >= 0; rang--) {
            tampon.put(octets[rang]);
        }
        return new CaptureChiffree(tampon.array(), capture.type());
    }

    @Override
    public Capture dechiffrer(LocataireId locataire, BilletId billet, CaptureChiffree capture) {
        byte[] contenu = capture.contenu();
        if (!Arrays.equals(Arrays.copyOf(contenu, LIAISON), liaison(locataire, billet))) {
            throw new IllegalStateException("Capture liée à un autre tenant ou à un autre billet");
        }
        byte[] octets = new byte[contenu.length - LIAISON];
        for (int rang = 0; rang < octets.length; rang++) {
            octets[rang] = contenu[contenu.length - 1 - rang];
        }
        return new Capture(octets, capture.type());
    }

    private static byte[] liaison(LocataireId locataire, BilletId billet) {
        return ByteBuffer.allocate(LIAISON).putLong(locataire.valeur().getMostSignificantBits())
                .putLong(locataire.valeur().getLeastSignificantBits()).putLong(billet.valeur().getMostSignificantBits())
                .putLong(billet.valeur().getLeastSignificantBits()).array();
    }
}
