package ca.vinaitsolution.pci.locataire.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Abonnement d'un tenant (MT-10 b, CA-5). */
public record LireAbonnementRequete(LocataireId locataire) {
}
