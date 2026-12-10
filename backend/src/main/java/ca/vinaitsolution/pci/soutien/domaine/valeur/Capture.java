package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Arrays;
import java.util.Objects;

/** Capture d'écran jointe à un billet (ST-68) : PNG ou JPEG reconnu par sa signature, au plus 3 Mio. Copiée, jamais exposée. */
public final class Capture {

    public static final int TAILLE_MAXIMALE = 3 * 1024 * 1024;
    static final String CHAMP = "capture";
    static final String INVALIDE = "soutien.capture-invalide";
    static final String TROP_GRANDE = "soutien.capture-trop-grande";

    private final byte[] octets;
    private final TypeCapture type;

    public Capture(byte[] octets, TypeCapture type) {
        Objects.requireNonNull(octets, "octets");
        Objects.requireNonNull(type, "type");
        if (octets.length > TAILLE_MAXIMALE) {
            throw ValidationEchouee.surLeChamp(CHAMP, TROP_GRANDE);
        }
        if (!type.reconnait(octets)) {
            throw ValidationEchouee.surLeChamp(CHAMP, INVALIDE);
        }
        this.octets = octets.clone();
        this.type = type;
    }

    public byte[] octets() {
        return octets.clone();
    }

    public TypeCapture type() {
        return type;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Capture capture && capture.type == type && Arrays.equals(capture.octets, octets);
    }

    @Override
    public int hashCode() {
        return 31 * type.hashCode() + Arrays.hashCode(octets);
    }

    /** Le contenu d'une capture n'apparaît jamais dans un journal (ADR 0060). */
    @Override
    public String toString() {
        return "Capture[" + type + ", " + octets.length + " octets]";
    }
}
