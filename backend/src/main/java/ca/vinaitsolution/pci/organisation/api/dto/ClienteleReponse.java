package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.Map;
import java.util.UUID;

/** Clientèle du catalogue désigné (ST-36 b) ; seules celles en vigueur s'attribuent à une unité. */
public record ClienteleReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
