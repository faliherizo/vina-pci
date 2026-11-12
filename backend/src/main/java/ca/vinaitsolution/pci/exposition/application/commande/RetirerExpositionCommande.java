package ca.vinaitsolution.pci.exposition.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public record RetirerExpositionCommande(LocataireId locataire, Cible cible, Optional<LocalDateTime> fin, Acteur auteur) {

    /** Patient et exposition visés. */
    public record Cible(UUID patient, UUID exposition) {
    }
}
