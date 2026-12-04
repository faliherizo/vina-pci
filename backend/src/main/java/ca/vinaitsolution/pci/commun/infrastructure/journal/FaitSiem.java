package ca.vinaitsolution.pci.commun.infrastructure.journal;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Fait de sécurité destiné au SIEM (ST-40) : catégorie et action ECS, issue, et champs ECS complémentaires (tenant, acteur,
 * méthode HTTP…). Ne doit jamais recevoir de renseignement personnel : ni patient, ni valeur d'identifiant, ni texte saisi.
 */
public record FaitSiem(CategorieSiem categorie, String action, boolean estReussi, Map<String, String> champs) {

    public static final String LOCATAIRE = "organization.id";
    public static final String ACTEUR = "user.id";

    public FaitSiem {
        Objects.requireNonNull(categorie, "categorie");
        Objects.requireNonNull(action, "action");
        champs = Collections.unmodifiableMap(new TreeMap<>(champs));
    }

    public static FaitSiem reussi(CategorieSiem categorie, String action) {
        return new FaitSiem(categorie, action, true, Map.of());
    }

    public static FaitSiem echoue(CategorieSiem categorie, String action) {
        return new FaitSiem(categorie, action, false, Map.of());
    }

    /** Copie munie d'un champ ECS de plus ; une valeur absente ou vide n'est pas ajoutée. */
    public FaitSiem avec(String champ, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return this;
        }
        Map<String, String> suite = new TreeMap<>(champs);
        suite.put(champ, valeur);
        return new FaitSiem(categorie, action, estReussi, suite);
    }
}
