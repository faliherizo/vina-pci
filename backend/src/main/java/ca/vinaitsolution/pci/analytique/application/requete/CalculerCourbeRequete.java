package ca.vinaitsolution.pci.analytique.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record CalculerCourbeRequete(LocataireId locataire, Optional<UUID> programme, Optional<UUID> installation,
                                    Optional<LocalDate> debut, Optional<LocalDate> fin, Optional<String> granularite) {
}
