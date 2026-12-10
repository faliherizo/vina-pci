package ca.vinaitsolution.pci.soutien.application.vue;

import java.util.Arrays;
import java.util.Objects;

/** Capture déchiffrée, prête à servir : octets et type d'image. Copiée à l'entrée et à la sortie, jamais journalisée. */
public record CaptureVue(byte[] octets, String media) {

    public CaptureVue {
        octets = Objects.requireNonNull(octets, "octets").clone();
        Objects.requireNonNull(media, "media");
    }

    @Override
    public byte[] octets() {
        return octets.clone();
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof CaptureVue capture && capture.media.equals(media) && Arrays.equals(capture.octets, octets);
    }

    @Override
    public int hashCode() {
        return 31 * media.hashCode() + Arrays.hashCode(octets);
    }

    @Override
    public String toString() {
        return "CaptureVue[" + media + "]";
    }
}
