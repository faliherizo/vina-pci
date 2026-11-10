package ca.vinaitsolution.pci.organisation.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;

/** Nouvelle installation ; sans date de début, elle est active dès aujourd'hui. */
public record CreerInstallationCommande(LocataireId locataire, String code, String nom, Optional<LocalDate> activeDu) {
}
