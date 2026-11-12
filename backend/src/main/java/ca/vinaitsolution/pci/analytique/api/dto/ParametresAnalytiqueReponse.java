package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;

/** Programmes, états et types d'exposition proposés aux formules. */
public record ParametresAnalytiqueReponse(List<ValeurAnalytiqueReponse> programmes, List<ValeurAnalytiqueReponse> etats,
                                          List<ValeurAnalytiqueReponse> typesExposition) {
}
