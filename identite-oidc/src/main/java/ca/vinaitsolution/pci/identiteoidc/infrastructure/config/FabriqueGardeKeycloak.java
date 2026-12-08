package ca.vinaitsolution.pci.identiteoidc.infrastructure.config;

import ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire.GardeAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.SourceAleatoire;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.FonctionEmpreinte;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.ServiceDefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.FabriqueGarde;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.RegistreDefiNotesSession;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.models.AuthenticatorConfigModel;

import java.time.Clock;
import java.util.Map;
import java.util.Objects;

/** Garde réglée par la configuration de l'exécution (console d'administration du royaume), défauts sinon. */
public final class FabriqueGardeKeycloak implements FabriqueGarde {

    /** Clé de configuration : plus grand nombre secret (difficulté). */
    public static final String REGLAGE_BORNE = "pci.defi.borne";
    /** Clé de configuration : durée de validité d'un défi, en secondes. */
    public static final String REGLAGE_VALIDITE = "pci.defi.validite-secondes";

    private final Clock horloge;
    private final SourceAleatoire aleatoire;
    private final FonctionEmpreinte empreinte;

    public FabriqueGardeKeycloak(Clock horloge, SourceAleatoire aleatoire) {
        this.horloge = Objects.requireNonNull(horloge, "horloge");
        this.aleatoire = Objects.requireNonNull(aleatoire, "aleatoire");
        this.empreinte = FonctionEmpreinte.sha256();
    }

    @Override
    public GardeAntiRobot pour(AuthenticationFlowContext contexte) {
        ServiceDefiAntiRobot service = new ServiceDefiAntiRobot(parametres(contexte.getAuthenticatorConfig()), horloge, aleatoire, empreinte);
        return new GardeAntiRobot(service, new RegistreDefiNotesSession(contexte.getAuthenticationSession()));
    }

    static ParametresDefi parametres(AuthenticatorConfigModel configuration) {
        if (configuration == null || configuration.getConfig() == null) {
            return ParametresDefi.parDefaut();
        }
        Map<String, String> reglages = configuration.getConfig();
        return ParametresDefi.lire(reglages.get(REGLAGE_BORNE), reglages.get(REGLAGE_VALIDITE));
    }
}
