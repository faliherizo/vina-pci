package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.util.Objects;

/** Partie secrète d'une clé : remise une seule fois à la personne, jamais conservée ni écrite dans une trace. */
public record SecretCle(String valeur) {

    public SecretCle {
        Objects.requireNonNull(valeur, "valeur");
        if (valeur.isEmpty()) {
            throw new IllegalArgumentException("Secret vide");
        }
    }

    @Override
    public String toString() {
        return "SecretCle[***]";
    }
}
