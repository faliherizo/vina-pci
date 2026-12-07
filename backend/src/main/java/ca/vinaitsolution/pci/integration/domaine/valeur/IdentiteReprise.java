package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Identification d'un usager lue dans un fichier de reprise du système maison (ST-53, réponse D-99) : nom, prénom et date de
 * naissance, qui permettent de créer son dossier s'il n'existe pas. Adresse et téléphone ne sont jamais repris (minimisation, Q-118).
 * Aucune valeur n'apparaît dans un {@code toString()}.
 */
public record IdentiteReprise(String nom, String prenom, LocalDate naissance) {

    public IdentiteReprise {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(prenom, "prenom");
        Objects.requireNonNull(naissance, "naissance");
    }

    @Override
    public String toString() {
        return "IdentiteReprise[***]";
    }
}
