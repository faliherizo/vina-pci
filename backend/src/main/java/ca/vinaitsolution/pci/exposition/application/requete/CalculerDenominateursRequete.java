package ca.vinaitsolution.pci.exposition.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record CalculerDenominateursRequete(LocataireId locataire, UUID installation, Optional<LocalDate> debut, Optional<LocalDate> fin) {
}
