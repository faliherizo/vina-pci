package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.util.Objects;

/** Capture chiffrée au repos (ADR 0060) : vecteur et texte chiffré, avec le type de l'image d'origine. Copiée, jamais exposée. */
public final class CaptureChiffree {

    private final byte[] contenu;
    private final TypeCapture type;

    public CaptureChiffree(byte[] contenu, TypeCapture type) {
        this.contenu = Objects.requireNonNull(contenu, "contenu").clone();
        this.type = Objects.requireNonNull(type, "type");
    }

    public byte[] contenu() {
        return contenu.clone();
    }

    public TypeCapture type() {
        return type;
    }

    @Override
    public String toString() {
        return "CaptureChiffree[" + type + "]";
    }
}
