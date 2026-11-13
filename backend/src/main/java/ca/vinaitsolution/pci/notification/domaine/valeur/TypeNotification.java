package ca.vinaitsolution.pci.notification.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Types de notification (MT-08 a, règle 1) : stratégies du code, chacune avec la vue de l'application vers laquelle elle mène. */
public enum TypeNotification {
    ALERTE_PORTEUR("/alertes"),
    MESSAGE_EN_EXCEPTION("/administration/integration"),
    /** Événement de sécurité détecté (ST-12 a) : signalement immédiat de CT-10.15.04 b. */
    EVENEMENT_SECURITE("/administration/securite");

    private final String chemin;

    TypeNotification(String chemin) {
        this.chemin = chemin;
    }

    public String chemin() {
        return chemin;
    }

    public static Optional<TypeNotification> parNom(String nom) {
        return Arrays.stream(values()).filter(type -> type.name().equals(nom)).findFirst();
    }
}
