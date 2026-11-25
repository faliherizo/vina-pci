package ca.vinaitsolution.pci.evenement.api.dto;

import java.util.List;
import java.util.UUID;

/** Formulaires désignés pour l'alerte de complication ; liste absente : aucune désignation (ST-23). */
public record AlertesComplicationDemande(List<UUID> formulaires) {
}
