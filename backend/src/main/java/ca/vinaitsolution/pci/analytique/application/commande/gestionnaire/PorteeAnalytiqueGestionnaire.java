package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PermissionAnalytique;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Périmètre des lectures analytiques (portée MT-07) : une installation de la portée (404 sinon), ou toutes celles de la portée. */
public class PorteeAnalytiqueGestionnaire {

    private final PorteeUtilisateur portee;

    public PorteeAnalytiqueGestionnaire(PorteeUtilisateur portee) {
        this.portee = portee;
    }

    /** Installations retenues : celle demandée, ou la portée de lecture (vide : tout le tenant, cas hors séjour compris). */
    public Optional<Set<UUID>> perimetre(Optional<UUID> installation) {
        if (installation.isEmpty()) {
            return portee.installationsAutorisees(PermissionAnalytique.LIRE.code());
        }
        if (!portee.autorise(PermissionAnalytique.LIRE.code(), installation.get().toString())) {
            throw new InstallationIntrouvable();
        }
        return Optional.of(Set.of(installation.get()));
    }

    /** Ventilation par médecin (ST-16 b, règle 13) : permission sur l'installation demandée, sinon 404 comme une installation hors portée. */
    public void exigerVentilationMedecin(UUID installation) {
        if (!portee.autorise(PermissionAnalytique.VENTILER_MEDECIN.code(), installation.toString())) {
            throw new InstallationIntrouvable();
        }
    }

    /** Export nominatif permis (CA-2) : sur l'installation demandée, ou sur tout le tenant si toute la portée est exportée. */
    public boolean permetNominatif(Optional<UUID> installation) {
        String permission = PermissionAnalytique.EXPORTER_NOMINATIF.code();
        return installation.map(lieu -> portee.autorise(permission, lieu.toString()))
                .orElseGet(() -> portee.installationsAutorisees(permission).isEmpty());
    }
}
