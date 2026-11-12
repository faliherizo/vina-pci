package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Déclaration d'un portage : agent, début, cas cité (facultatif). Ni tenant ni auteur acceptés du client. */
public record PortageDemande(UUID agentId, LocalDate debut, UUID casId) {
}
