package ca.vinaitsolution.pci.retention.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

/** Contenu d'un document de l'archive du tenant. */
public record ConsulterArchiveRequete(LocataireId locataire, UUID document) {
}
