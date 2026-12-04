package ca.vinaitsolution.pci.patient.domaine.valeur;

import java.util.Objects;

/**
 * Nom et prénom chiffrés avec la clé du tenant, liés au patient, et empreinte du nom normalisé (recherche exacte) : la base ne
 * contient jamais le nom en clair (B.10.10, addenda 03, réponse 63 ; ADR 0040).
 */
public record NomProtege(ValeurChiffree nom, ValeurChiffree prenom, Empreinte empreinteNom) {

    public NomProtege {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(prenom, "prenom");
        Objects.requireNonNull(empreinteNom, "empreinteNom");
    }

    @Override
    public String toString() {
        return "NomProtege[***]";
    }
}
