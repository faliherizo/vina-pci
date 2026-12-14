package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PermissionTransmission;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Portées d'utilisateur d'exemple pour la file des transmissions (ST-76). */
public final class PorteesFixes {

    private PorteesFixes() {
    }

    /** Toutes les permissions, sur tout le tenant. */
    public static PorteeUtilisateur administrateur() {
        return permission -> Optional.empty();
    }

    /** `transmission.saisir` seulement : aucune installation pour `transmission.administrer`. */
    public static PorteeUtilisateur conseillere() {
        return permission -> PermissionTransmission.ADMINISTRER.code().equals(permission) ? Optional.of(Set.of()) : Optional.empty();
    }

    /** `transmission.administrer` détenue sur une seule installation. */
    public static PorteeUtilisateur administrateurDUneInstallation(UUID installation) {
        return permission -> Optional.of(Set.of(installation));
    }
}
