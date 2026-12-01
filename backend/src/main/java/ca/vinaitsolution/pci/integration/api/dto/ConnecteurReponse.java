package ca.vinaitsolution.pci.integration.api.dto;

import java.util.UUID;

public record ConnecteurReponse(UUID id, String code, String nom, String systemeSource, UUID installationId, String typeDossier,
                                String typeProvincial, boolean installationParMessage, boolean actif) {
}
