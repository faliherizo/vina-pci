package ca.vinaitsolution.pci.identiteoidc.domaine.port;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;

import java.util.Optional;

/** Défi en attente d'une session d'authentification : un seul à la fois, retiré à la lecture (usage unique). */
public interface RegistreDefi {

    /** Conserve ce défi ; il remplace le précédent. */
    void conserver(DefiAntiRobot defi);

    /** Retire et rend le défi en attente ; un second appel ne rend plus rien. */
    Optional<DefiAntiRobot> retirer();
}
