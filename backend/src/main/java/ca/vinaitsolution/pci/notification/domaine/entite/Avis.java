package ca.vinaitsolution.pci.notification.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/**
 * Avis dans l'application (ST-32, R-1) : type et moment seulement, jamais une donnée de l'événement ni un renseignement de santé.
 * Un seul avis par événement pour tout le tenant ; sa visibilité tient aux permissions du lecteur.
 */
public record Avis(LocataireId locataire, AvisId id, TypeNotification type, Instant emisLe) {

    public Avis {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(emisLe, "emisLe");
    }

    /** Visible du lecteur qui détient la permission de la vue vers laquelle l'avis mène (R-2). */
    public boolean estVisibleAvec(Set<String> permissions) {
        return permissions.contains(type.permission());
    }
}
