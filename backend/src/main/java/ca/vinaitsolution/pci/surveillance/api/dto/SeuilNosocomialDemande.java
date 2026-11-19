package ca.vinaitsolution.pci.surveillance.api.dto;

/** Seuil d'acquisition nosocomiale en heures (1 à 720) ; nul : retiré. */
public record SeuilNosocomialDemande(Integer seuilHeures) {
}
