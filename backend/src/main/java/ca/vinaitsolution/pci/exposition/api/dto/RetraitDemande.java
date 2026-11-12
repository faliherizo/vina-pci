package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.LocalDateTime;

/** Fin de l'exposition (règle 2). */
public record RetraitDemande(LocalDateTime fin) {
}
