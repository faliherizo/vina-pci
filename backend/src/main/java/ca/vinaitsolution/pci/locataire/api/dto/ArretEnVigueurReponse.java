package ca.vinaitsolution.pci.locataire.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Arrêt annoncé par le bandeau du tenant (ST-41) : période et message dans les deux langues, le client choisit la sienne. */
public record ArretEnVigueurReponse(UUID id, Instant debut, Instant fin, String messageFr, String messageEn) {
}
