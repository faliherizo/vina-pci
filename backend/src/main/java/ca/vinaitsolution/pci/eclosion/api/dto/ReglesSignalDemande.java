package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.List;

/** Règles de signal du tenant, remplacées en bloc. */
public record ReglesSignalDemande(List<RegleSignalDemande> regles) {
}
