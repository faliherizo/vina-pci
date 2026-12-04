package ca.vinaitsolution.pci.mortalite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

/** Complément d'un décès actif (ST-34, R-8) : cause et imputabilité saisies, brutes ; la date ne change pas. */
public record CompleterDecesCommande(LocataireId locataire, Cible cible, Saisie saisie, Acteur auteur) {

    /** Patient et décès visés. */
    public record Cible(UUID patient, UUID deces) {
    }

    /** Cause et imputabilité brutes ; chaque champ absent ou invalide devient une erreur de champ. */
    public record Saisie(Optional<String> cause, Optional<String> imputabilite) {
        @Override
        public String toString() {
            return "Saisie[***]";
        }
    }
}
