package ca.vinaitsolution.pci.locataire.application.vue;

import java.time.Instant;
import java.util.UUID;

/** Arrêt annoncé au tenant par le bandeau (ST-41) : période et message ; jamais les autres tenants visés. */
public record ArretEnVigueurVue(UUID id, Instant debut, Instant fin, String messageFr, String messageEn) {
}
