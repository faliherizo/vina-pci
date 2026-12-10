package ca.vinaitsolution.pci.soutien.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

public record LireCaptureDemandeurRequete(LocataireId locataire, Acteur demandeur, BilletId billet) {
}
