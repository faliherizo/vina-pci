package ca.vinaitsolution.pci.evenement.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Champ d'un formulaire publié : type, obligatoire, contraintes, options en vigueur (liste). */
public record ChampSaisieReponse(String code, Map<String, String> libelles, String type, boolean estObligatoire, Integer longueurMaximale,
                                 BigDecimal minimum, BigDecimal maximum, List<OptionReponse> options) {
}
