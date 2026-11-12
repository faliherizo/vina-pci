package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record DeciderCasCommande(LocataireId locataire, UUID cas, int version, Choix choix, Acteur auteur) {

    /** État d'arrivée et motif choisis ; un choix absent est refusé sur son champ. */
    public record Choix(Optional<UUID> etat, Optional<UUID> motif) {
    }
}
