package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire.GardeAntiRobot;

import org.keycloak.authentication.AuthenticationFlowContext;

/** Construit la garde d'une requête de connexion : réglages de l'exécution du flux et session d'authentification courante. */
@FunctionalInterface
public interface FabriqueGarde {

    GardeAntiRobot pour(AuthenticationFlowContext contexte);
}
