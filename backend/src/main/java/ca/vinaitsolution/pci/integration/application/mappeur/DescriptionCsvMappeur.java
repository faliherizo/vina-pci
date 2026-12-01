package ca.vinaitsolution.pci.integration.application.mappeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.application.vue.SaisieCsvVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionCsv;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Saisie → description d'un CSV (ST-29) : séparateur d'un caractère (virgule par défaut), champs nommés par leur code, formats par
 * défaut {@code yyyy-MM-dd HH:mm} et {@code yyyy-MM-dd}. Un champ inconnu est refusé sur {@code description.colonnes}.
 */
public final class DescriptionCsvMappeur {

    public static final String MOMENT_PAR_DEFAUT = "yyyy-MM-dd HH:mm";
    public static final String NAISSANCE_PAR_DEFAUT = "yyyy-MM-dd";
    static final String CHAMP_INCONNU = "integration.csv.champ-inconnu";
    private static final char SANS_SEPARATEUR = '\0';

    private DescriptionCsvMappeur() {
    }

    public static DescriptionCsv description(SaisieCsvVue saisie) {
        return new DescriptionCsv(separateur(saisie.separateur()), colonnes(saisie.colonnes()), saisie.evenements(),
                new DescriptionCsv.Formats(Optional.ofNullable(saisie.formatMoment()).orElse(MOMENT_PAR_DEFAUT),
                        Optional.ofNullable(saisie.formatNaissance()).orElse(NAISSANCE_PAR_DEFAUT)));
    }

    private static char separateur(String saisi) {
        if (saisi == null) {
            return ',';
        }
        return saisi.length() == 1 ? saisi.charAt(0) : SANS_SEPARATEUR;
    }

    private static Map<ChampCsv, String> colonnes(Map<String, String> saisies) {
        Map<ChampCsv, String> colonnes = new EnumMap<>(ChampCsv.class);
        saisies.forEach((champ, colonne) -> colonnes.put(champ(champ), colonne));
        return colonnes;
    }

    private static ChampCsv champ(String code) {
        return Arrays.stream(ChampCsv.values()).filter(champ -> champ.name().equals(code)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("description.colonnes", CHAMP_INCONNU));
    }
}
