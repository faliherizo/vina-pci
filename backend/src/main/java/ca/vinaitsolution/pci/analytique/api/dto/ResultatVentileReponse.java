package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;

/** Taux ventilé (ST-16 b) : taux global, axe, lignes par valeur, cas non attribués (sans taux). */
public record ResultatVentileReponse(ResultatIndicateurReponse global, String axe, List<LigneVentileeReponse> lignes, long nonAttribues) {
}
