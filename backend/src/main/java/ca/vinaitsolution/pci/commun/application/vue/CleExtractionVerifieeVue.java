package ca.vinaitsolution.pci.commun.application.vue;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Clé d'extraction reconnue (ST-45, ADR 0049) : tenant et personne qui l'ont émise, identifiant de la clé, période de validité. Ne porte
 * jamais le secret.
 */
public record CleExtractionVerifieeVue(LocataireId locataire, String sujet, UUID cle, Instant emiseLe, Instant expireLe) {

    public CleExtractionVerifieeVue {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(sujet, "sujet");
        Objects.requireNonNull(cle, "cle");
        Objects.requireNonNull(emiseLe, "emiseLe");
        Objects.requireNonNull(expireLe, "expireLe");
    }
}
