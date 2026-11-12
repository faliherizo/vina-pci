package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.Map;
import java.util.UUID;

/** Valeur d'un catalogue désigné. */
public record ValeurEclosionReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
