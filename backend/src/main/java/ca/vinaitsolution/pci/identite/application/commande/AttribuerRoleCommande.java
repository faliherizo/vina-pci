package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.util.Optional;
import java.util.UUID;

/** Attribution d'un rôle par {@code demandeur} ; sans installation, pour tout le tenant. */
public record AttribuerRoleCommande(LocataireId locataire, Acteur demandeur, UtilisateurId utilisateur, RoleId role,
                                    Optional<UUID> installation) {
}
