package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.LocalDate;

/** Date d'effet absente (null) : aujourd'hui. */
public record PublicationDemande(LocalDate effetDu) {
}
