package ca.vinaitsolution.pci.analytique.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Installation absente : refusée par champ (règle 3). */
public record CalculerIndicateurRequete(LocataireId locataire, UUID indicateur, Optional<UUID> installation, Optional<LocalDate> debut,
                                        Optional<LocalDate> fin) {
}
