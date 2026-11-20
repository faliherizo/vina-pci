package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;

/**
 * Taux ventilé (ST-16 b, règles 9 et 10) : taux global de l'installation sur la période, une ligne par valeur de l'axe, et le nombre de
 * cas non attribués (sans séjour, ou dont le séjour n'a pas de valeur pour l'axe), sans taux.
 */
public record ResultatVentileVue(ResultatIndicateurVue global, String axe, List<LigneVentileeVue> lignes, long nonAttribues) {

    public ResultatVentileVue {
        lignes = List.copyOf(lignes);
    }
}
