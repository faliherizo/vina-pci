package ca.vinaitsolution.pci.notification.domaine.valeur;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Types de notification (MT-08 a, règle 1) : stratégies du code, chacune avec la vue de l'application vers laquelle elle mène et la
 * permission de cette vue, qui rend son avis visible dans l'application (ST-32, R-2).
 */
public enum TypeNotification {
    ALERTE_PORTEUR("/alertes", "alerte.lire"),
    MESSAGE_EN_EXCEPTION("/administration/integration", "integration.lire"),
    /** Événement de sécurité détecté (ST-12 a) : signalement immédiat de CT-10.15.04 b. */
    EVENEMENT_SECURITE("/administration/securite", "securite.evenements.gerer"),
    /** Complication saisie d'un formulaire désigné par le tenant (ST-23, ADR 0035) : mène au rapport des événements. */
    COMPLICATION("/analytique/evenements", "evenement.lire"),
    /** Porteur ou usager sous précautions attendu en clinique (ST-51, eRDV) : mène à la liste des porteurs attendus. */
    PORTEUR_ATTENDU("/parcours/rendez-vous-attendus", "parcours.lire");

    private final String chemin;
    private final String permission;

    TypeNotification(String chemin, String permission) {
        this.chemin = chemin;
        this.permission = permission;
    }

    public String chemin() {
        return chemin;
    }

    public String permission() {
        return permission;
    }

    /** Types dont l'avis est visible avec ces permissions (ST-32, R-2). */
    public static Set<TypeNotification> visibles(Set<String> permissions) {
        return Arrays.stream(values()).filter(type -> permissions.contains(type.permission))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(TypeNotification.class)));
    }

    public static Optional<TypeNotification> parNom(String nom) {
        return Arrays.stream(values()).filter(type -> type.name().equals(nom)).findFirst();
    }
}
