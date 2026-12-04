package ca.vinaitsolution.pci.notification.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Objects;

/** Paramètres des notifications du tenant (ST-32, R-5) : le canal courriel, actif par défaut, peut être désactivé. */
public record ParametresNotification(LocataireId locataire, boolean estCourrielActif) {

    public ParametresNotification {
        Objects.requireNonNull(locataire, "locataire");
    }

    /** Valeurs d'un tenant qui n'a rien paramétré : le courriel reste actif, comme avant ST-32. */
    public static ParametresNotification parDefaut(LocataireId locataire) {
        return new ParametresNotification(locataire, true);
    }
}
