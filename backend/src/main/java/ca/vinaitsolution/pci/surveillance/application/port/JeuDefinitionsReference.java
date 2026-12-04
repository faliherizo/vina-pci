package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.surveillance.application.vue.JeuReferenceVue;

import java.util.Optional;

/** Jeu de définitions de référence en vigueur, livré par l'éditeur (ST-31, ADR 0045) ; vide si l'installation n'en a aucun. */
public interface JeuDefinitionsReference {

    Optional<JeuReferenceVue> courant();
}
