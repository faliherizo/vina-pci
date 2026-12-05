package ca.vinaitsolution.pci.integration.application.mappeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Saisie → description d'un fichier de reprise d'une nature (ST-47, ST-48) : sans description, le gabarit publié de la nature ;
 * sinon séparateur d'un caractère et format des dates (ceux du gabarit par défaut), données nommées par leur code. Une donnée
 * inconnue de la nature est refusée sur {@code description.colonnes}.
 */
public final class DescriptionRepriseMappeur {

    private static final char SANS_SEPARATEUR = '\0';

    private DescriptionRepriseMappeur() {
    }

    public static <C extends Enum<C> & ChampRepris> DescriptionReprise<C> description(Optional<SaisieRepriseVue.Description> saisie,
                                                                                     DescriptionReprise<C> gabarit) {
        return saisie.map(decrite -> gabarit.decrite(separateur(decrite.separateur(), gabarit.separateur()),
                colonnes(gabarit, decrite.colonnes()), Optional.ofNullable(decrite.formatDate()).orElse(gabarit.formatDate())))
                .orElse(gabarit);
    }

    private static char separateur(String saisi, char parDefaut) {
        if (saisi == null) {
            return parDefaut;
        }
        return saisi.length() == 1 ? saisi.charAt(0) : SANS_SEPARATEUR;
    }

    private static <C extends Enum<C> & ChampRepris> Map<C, String> colonnes(DescriptionReprise<C> gabarit, Map<String, String> saisies) {
        Map<C, String> colonnes = new HashMap<>();
        saisies.forEach((champ, colonne) -> colonnes.put(champ(gabarit, champ), colonne));
        return colonnes;
    }

    private static <C extends Enum<C> & ChampRepris> C champ(DescriptionReprise<C> gabarit, String code) {
        return gabarit.donnees().stream().filter(champ -> champ.name().equals(code)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("description.colonnes", DescriptionCsvMappeur.CHAMP_INCONNU));
    }
}
