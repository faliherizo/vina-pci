package ca.vinaitsolution.pci.alerte.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDateTime;
import java.util.UUID;

/** Contacts d'un patient index sur une période, durée d'exposition minimale facultative en minutes (ST-17). */
public record RechercherContactsRequete(LocataireId locataire, UUID patient, LocalDateTime debut, LocalDateTime fin, Integer minutesMinimales) {
}
