package ca.vinaitsolution.pci.commun.application.port;

import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;

import java.util.Optional;

/**
 * Vérification d'une clé d'extraction personnelle pour la chaîne de sécurité commune (ST-45, ADR 0049, module extraction) : vide si la
 * clé est illisible, inconnue, révoquée ou expirée, sans dire laquelle de ces raisons s'applique.
 */
public interface VerificationCleExtraction {

    Optional<CleExtractionVerifieeVue> verifier(String cle);
}
