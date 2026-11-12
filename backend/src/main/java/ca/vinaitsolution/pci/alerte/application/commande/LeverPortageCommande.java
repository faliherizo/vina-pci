package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public record LeverPortageCommande(LocataireId locataire, Cible cible, Optional<LocalDate> fin, Optional<UUID> motif, Acteur auteur) {

    /** Patient et portage visés par l'URL. */
    public record Cible(UUID patient, UUID portage) {
    }
}
