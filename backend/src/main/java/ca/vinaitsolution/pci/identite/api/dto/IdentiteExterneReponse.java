package ca.vinaitsolution.pci.identite.api.dto;

import java.util.UUID;

public record IdentiteExterneReponse(UUID id, String emetteur, String sujetExterne) {
}
