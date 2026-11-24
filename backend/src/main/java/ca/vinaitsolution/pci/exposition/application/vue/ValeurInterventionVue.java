package ca.vinaitsolution.pci.exposition.application.vue;

import java.util.Optional;

/** Valeur d'un axe d'intervention (ST-21) : clé stable, code saisi, nom affichable (chirurgien seulement). */
public record ValeurInterventionVue(String cle, String code, Optional<String> nom) {
}
