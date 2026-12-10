package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Formats de capture admis, reconnus par leur signature binaire et non par le type annoncé (ADR 0060). */
public enum TypeCapture {
    PNG("image/png", new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}),
    JPEG("image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

    private final String media;
    private final byte[] signature;

    TypeCapture(String media, byte[] signature) {
        this.media = media;
        this.signature = signature;
    }

    public String media() {
        return media;
    }

    public static Optional<TypeCapture> duMedia(String media) {
        return Arrays.stream(values()).filter(type -> type.media.equals(media)).findFirst();
    }

    boolean reconnait(byte[] octets) {
        return octets.length >= signature.length && Arrays.equals(Arrays.copyOf(octets, signature.length), signature);
    }
}
