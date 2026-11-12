package ca.vinaitsolution.pci.eclosion.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;

/** {@code aujourdhui} : dernier jour de la fenêtre de chaque règle (horloge injectée par l'appelant). */
public record ListerSignauxRequete(LocataireId locataire, LocalDate aujourdhui) {
}
