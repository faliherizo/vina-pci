package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.UUID;

/** Dénominateur d'un type : jours-exposition ou nombre d'expositions. */
public record DenominateurReponse(UUID typeId, String mode, long valeur) {
}
