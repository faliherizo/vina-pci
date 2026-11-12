package ca.vinaitsolution.pci.evenement.api.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Version publiée d'un formulaire, prête à la saisie ou à l'affichage. */
public record FormulaireSaisieReponse(UUID id, String code, Map<String, String> libelles, int version, List<ChampSaisieReponse> champs) {
}
