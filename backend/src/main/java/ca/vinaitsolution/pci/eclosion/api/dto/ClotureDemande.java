package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.LocalDate;

/** Date de fin de l'éclosion (règle 3). */
public record ClotureDemande(LocalDate fin) {
}
