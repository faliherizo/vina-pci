package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.LocalDate;

/** {@code effetDu} absent (null) pour un brouillon. */
public record NumeroVersionReponse(int numero, LocalDate effetDu) {
}
