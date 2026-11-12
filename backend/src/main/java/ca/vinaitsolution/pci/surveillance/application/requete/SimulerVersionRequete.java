package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

/** Simulation de la version {@code numero} sur les {@code jours} derniers jours de résultats reçus (1 à 90). */
public record SimulerVersionRequete(LocataireId locataire, UUID definition, int numero, int jours) {
}
