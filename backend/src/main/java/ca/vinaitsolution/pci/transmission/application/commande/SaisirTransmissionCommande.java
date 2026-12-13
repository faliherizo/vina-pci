package ca.vinaitsolution.pci.transmission.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

/** Déclaration SI-SPIN que la personne authentifiée vient de saisir à la main (ST-76, CA-4). */
public record SaisirTransmissionCommande(LocataireId locataire, UUID transmission, Acteur auteur) {
}
