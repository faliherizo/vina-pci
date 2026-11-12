package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Ouverture d'une éclosion. Ni tenant, ni auteur, ni version acceptés du client. */
public record EclosionDemande(String numero, UUID categorieId, UUID agentId, LocalDate debut, List<UUID> lieux, List<UUID> mesures) {
}
