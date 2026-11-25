package ca.vinaitsolution.pci.mortalite.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.critere.CriteresMortalite;

public record RapporterMortaliteRequete(LocataireId locataire, CriteresMortalite criteres) {
}
