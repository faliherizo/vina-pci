package ca.vinaitsolution.pci.soutien.application.validator;

import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.ContenuBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;

import java.util.Optional;

/** Signalement validé : contenu, priorité et capture éventuelle. */
public record SaisieValidee(ContenuBillet contenu, Priorite priorite, Optional<Capture> capture) {
}
