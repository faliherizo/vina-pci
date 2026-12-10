package ca.vinaitsolution.pci.soutien.application.commande;

import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

/** Statut visé par l'éditeur : {@code RESOLU} ou {@code FERME} (ST-68, CA-5). */
public record ChangerStatutBilletCommande(BilletId billet, String statut) {
}
