package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;

import java.time.LocalDate;

public record RemplacerCorrespondanceCommande(LocataireId locataire, CatalogueId catalogue,
                                              CorrespondanceId correspondance, ValeurCatalogueId nouvelleValeur,
                                              LocalDate date) {
}
