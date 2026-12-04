package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.UUID;

/** {@code clienteleId} absent (null) : l'unité n'a plus de clientèle (ST-36 b). */
public record ClienteleUniteDemande(UUID clienteleId) {
}
