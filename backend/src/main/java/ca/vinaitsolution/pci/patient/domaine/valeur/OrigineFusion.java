package ca.vinaitsolution.pci.patient.domaine.valeur;

import java.util.Objects;

/** Provenance d'une fusion (ex. « ADT A40 MSG-0001 ») : texte technique, jamais un identifiant du patient. */
public record OrigineFusion(String texte) {

    static final int LONGUEUR_MAXIMALE = 120;

    public OrigineFusion {
        Objects.requireNonNull(texte, "texte");
        if (texte.isBlank() || texte.length() > LONGUEUR_MAXIMALE) {
            throw new IllegalArgumentException("Origine de fusion invalide");
        }
    }
}
