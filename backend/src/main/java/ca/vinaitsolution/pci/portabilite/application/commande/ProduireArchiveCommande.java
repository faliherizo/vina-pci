package ca.vinaitsolution.pci.portabilite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.io.OutputStream;

/** Archive d'un export déjà consigné, écrite dans {@code sortie}. */
public record ProduireArchiveCommande(LocataireId locataire, OutputStream sortie) {
}
