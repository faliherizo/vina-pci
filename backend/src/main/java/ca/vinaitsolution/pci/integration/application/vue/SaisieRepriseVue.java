package ca.vinaitsolution.pci.integration.application.vue;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres d'une reprise saisis par le pilote (ST-47) : type d'identifiant du patient porté par le fichier, système source des codes
 * (correspondances MT-04) et, pour un fichier qui ne suit pas le gabarit, sa description.
 */
public record SaisieRepriseVue(String typeIdentifiant, String systemeSource, Optional<Description> description) {

    public SaisieRepriseVue {
        Objects.requireNonNull(description, "description");
    }

    /** Description saisie : séparateur, colonne de chaque donnée par son code, format des dates ; une valeur absente prend celle du gabarit. */
    public record Description(String separateur, Map<String, String> colonnes, String formatDate) {

        public Description {
            colonnes = colonnes == null ? Map.of() : Map.copyOf(colonnes);
        }
    }
}
