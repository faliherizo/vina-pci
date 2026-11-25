package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.CodeInvitation;
import ca.vinaitsolution.pci.identite.domaine.valeur.ReferenceExterne;

/** Acceptation d'une invitation par la personne que le fournisseur vient d'authentifier. */
public record AccepterInvitationCommande(LocataireId locataire, ReferenceExterne reference, CodeInvitation code) {
}
