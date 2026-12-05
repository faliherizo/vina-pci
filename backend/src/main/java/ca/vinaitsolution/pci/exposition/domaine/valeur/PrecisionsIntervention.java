package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;
import java.util.Optional;

/**
 * Précisions d'une intervention (ST-21, ADR 0033) : chirurgien et type de chirurgie (code de la nomenclature du tenant), facultatifs
 * pour toute exposition. Un texte vide n'est pas une précision. Le chirurgien n'est désigné que par son code dans le catalogue du
 * tenant (ST-37, ADR 0046) : aucun nom n'est conservé dans l'exposition.
 */
public record PrecisionsIntervention(Optional<Chirurgien> chirurgien, Optional<String> typeChirurgie) {

    public static final int CODE_MAXIMAL = 20;
    /** Longueur d'un code de valeur du référentiel (ST-37). */
    public static final int CODE_CHIRURGIEN_MAXIMAL = 40;
    public static final PrecisionsIntervention AUCUNE = new PrecisionsIntervention(Optional.empty(), Optional.empty());

    public PrecisionsIntervention {
        Objects.requireNonNull(chirurgien, "chirurgien");
        Objects.requireNonNull(typeChirurgie, "typeChirurgie");
        if (typeChirurgie.filter(code -> code.isBlank() || code.length() > CODE_MAXIMAL).isPresent()) {
            throw new IllegalArgumentException("type de chirurgie invalide");
        }
    }

    /** Chirurgien désigné par le code de sa valeur dans le catalogue des chirurgiens du tenant (1 à 40 caractères). */
    public record Chirurgien(String code) {

        public Chirurgien {
            Objects.requireNonNull(code, "code");
            if (code.isBlank() || code.length() > CODE_CHIRURGIEN_MAXIMAL) {
                throw new IllegalArgumentException("chirurgien invalide");
            }
        }
    }
}
