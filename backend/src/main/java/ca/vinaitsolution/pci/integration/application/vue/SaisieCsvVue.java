package ca.vinaitsolution.pci.integration.application.vue;

import java.util.Map;

/**
 * Description d'un CSV d'admissions telle que saisie (ST-29) : séparateur, colonne de chaque champ, valeur du fichier par événement
 * HL7, formats du moment et de la naissance ; une valeur absente prend la valeur par défaut.
 */
public record SaisieCsvVue(String separateur, Map<String, String> colonnes, Map<String, String> evenements, String formatMoment,
                           String formatNaissance) {

    public SaisieCsvVue {
        colonnes = colonnes == null ? Map.of() : Map.copyOf(colonnes);
        evenements = evenements == null ? Map.of() : Map.copyOf(evenements);
    }
}
