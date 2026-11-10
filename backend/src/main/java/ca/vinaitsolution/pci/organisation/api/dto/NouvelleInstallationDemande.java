package ca.vinaitsolution.pci.organisation.api.dto;

import java.time.LocalDate;

public record NouvelleInstallationDemande(String code, String nom, LocalDate activeDu) {
}
