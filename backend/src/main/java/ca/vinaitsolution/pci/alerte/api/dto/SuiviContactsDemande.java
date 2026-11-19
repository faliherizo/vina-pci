package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Contacts à mettre sous suivi : patients, agent (valeur du catalogue désigné), début, cas index éventuel (ST-17). */
public record SuiviContactsDemande(List<UUID> patients, UUID agentId, LocalDate debut, UUID casId) {
}
