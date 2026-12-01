package ca.vinaitsolution.pci.integration.api.dto;

import java.util.UUID;

public record NouveauConnecteurDemande(String code, String nom, String systemeSource, UUID installationId, String typeDossier,
                                       String typeProvincial, Boolean installationParMessage) {
}
