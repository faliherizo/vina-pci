package ca.vinaitsolution.pci.precaution.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

/** Catalogues désignés (vide : désignation retirée) pour les types, les motifs et les motifs de levée. */
public record DesignerParametresPrecautionCommande(LocataireId locataire, Optional<UUID> types, Optional<UUID> motifs,
                                                   Optional<UUID> motifsLevee) {
}
