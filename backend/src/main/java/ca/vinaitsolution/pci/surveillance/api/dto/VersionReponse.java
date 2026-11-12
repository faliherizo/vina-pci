package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.LocalDate;
import java.util.List;

/** {@code effetDu} et {@code approbateur} absents (null) pour un brouillon. */
public record VersionReponse(int numero, List<CritereReponse> criteres, String auteur, LocalDate effetDu, String approbateur) {
}
