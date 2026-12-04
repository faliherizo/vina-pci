package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.Map;

/** Jeu de définitions de référence comparé aux définitions du tenant (ST-31). */
public record JeuReferenceReponse(String revision, List<DefinitionReference> definitions) {

    /** {@code etat} : NOUVELLE, MODIFIEE, A_JOUR, A_COMPLETER, BROUILLON_EN_COURS ; {@code manquants} : codes introuvables. */
    public record DefinitionReference(String code, Map<String, String> libelles, String etat, List<String> manquants) {
    }
}
