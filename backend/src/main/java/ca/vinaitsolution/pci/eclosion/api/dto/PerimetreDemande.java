package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.List;
import java.util.UUID;

/** Lieux et mesures d'une éclosion ouverte (règle 5). */
public record PerimetreDemande(List<UUID> lieux, List<UUID> mesures) {
}
