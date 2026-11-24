package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;
import java.util.Optional;

/**
 * Précisions d'une intervention (ST-21, ADR 0033) : chirurgien (code et nom affichable) et type de chirurgie (code de la nomenclature
 * du tenant), facultatifs pour toute exposition. Un texte vide n'est pas une précision.
 */
public record PrecisionsIntervention(Optional<Chirurgien> chirurgien, Optional<String> typeChirurgie) {

    public static final int CODE_MAXIMAL = 20;
    public static final int NOM_MAXIMAL = 250;
    public static final PrecisionsIntervention AUCUNE = new PrecisionsIntervention(Optional.empty(), Optional.empty());

    public PrecisionsIntervention {
        Objects.requireNonNull(chirurgien, "chirurgien");
        Objects.requireNonNull(typeChirurgie, "typeChirurgie");
        if (typeChirurgie.filter(code -> code.isBlank() || code.length() > CODE_MAXIMAL).isPresent()) {
            throw new IllegalArgumentException("type de chirurgie invalide");
        }
    }

    /** Chirurgien du système source ou de la saisie : code (1 à 20 caractères) et nom affichable (250 au plus, éventuellement vide). */
    public record Chirurgien(String code, String nom) {

        public Chirurgien {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(nom, "nom");
            if (code.isBlank() || code.length() > CODE_MAXIMAL || nom.length() > NOM_MAXIMAL) {
                throw new IllegalArgumentException("chirurgien invalide");
            }
        }
    }
}
