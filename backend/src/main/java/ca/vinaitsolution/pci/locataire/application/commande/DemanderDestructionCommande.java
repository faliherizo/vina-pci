package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Demande motivée, confirmée par la saisie du code du tenant. */
public record DemanderDestructionCommande(LocataireId locataire, String motif, String codeConfirmation, Acteur demandeur) {
}
