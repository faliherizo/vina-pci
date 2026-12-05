package ca.vinaitsolution.pci.integration.application.mappeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Saisie → description d'un fichier de reprise des portages (ST-47) : sans description, le gabarit publié ; sinon séparateur d'un
 * caractère et format des dates (ceux du gabarit par défaut), données nommées par leur code. Une donnée inconnue est refusée sur
 * {@code description.colonnes}.
 */
public final class DescriptionRepriseMappeur {

    private static final char SANS_SEPARATEUR = '\0';

    private DescriptionRepriseMappeur() {
    }

    public static DescriptionReprise description(Optional<SaisieRepriseVue.Description> saisie) {
        return saisie.map(DescriptionRepriseMappeur::decrite).orElse(DescriptionReprise.GABARIT_PORTAGES);
    }

    private static DescriptionReprise decrite(SaisieRepriseVue.Description saisie) {
        DescriptionReprise gabarit = DescriptionReprise.GABARIT_PORTAGES;
        return new DescriptionReprise(separateur(saisie.separateur(), gabarit.separateur()), colonnes(saisie.colonnes()),
                Optional.ofNullable(saisie.formatDate()).orElse(gabarit.formatDate()));
    }

    private static char separateur(String saisi, char parDefaut) {
        if (saisi == null) {
            return parDefaut;
        }
        return saisi.length() == 1 ? saisi.charAt(0) : SANS_SEPARATEUR;
    }

    private static Map<ChampPortageRepris, String> colonnes(Map<String, String> saisies) {
        Map<ChampPortageRepris, String> colonnes = new EnumMap<>(ChampPortageRepris.class);
        saisies.forEach((champ, colonne) -> colonnes.put(champ(champ), colonne));
        return colonnes;
    }

    private static ChampPortageRepris champ(String code) {
        return Arrays.stream(ChampPortageRepris.values()).filter(champ -> champ.name().equals(code)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("description.colonnes", DescriptionCsvMappeur.CHAMP_INCONNU));
    }
}
