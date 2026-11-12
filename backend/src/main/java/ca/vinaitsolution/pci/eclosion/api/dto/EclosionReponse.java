package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Ligne du registre ; {@code fin} nulle : ouverte. */
public record EclosionReponse(UUID id, String numero, UUID categorieId, UUID agentId, LocalDate debut, LocalDate fin, List<UUID> lieux,
                              int nombreCas) {
}
