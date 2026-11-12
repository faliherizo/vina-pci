package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.Objects;

/** Lien d'un cas à une éclosion (règle 2, CA-2) : justification obligatoire, auteur et moment tracés. */
public record Rattachement(CasRef cas, String justification, Signature signature) {

    public static final int LONGUEUR_MAXIMALE = 500;

    public Rattachement {
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(justification, "justification");
        Objects.requireNonNull(signature, "signature");
        if (!estJustifiee(justification)) {
            throw new IllegalArgumentException("justification invalide");
        }
    }

    public static boolean estJustifiee(String texte) {
        return !texte.isBlank() && texte.length() <= LONGUEUR_MAXIMALE;
    }
}
