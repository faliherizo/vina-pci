package ca.vinaitsolution.pci.identiteoidc.infrastructure.config;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.ParametresDefi;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.FabriqueGarde;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.FormulaireConnexionAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur.SourceAleatoireSecurisee;

import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordFormFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.provider.ProviderConfigProperty;

import java.time.Clock;
import java.util.List;

/**
 * Fabrique déclarée à Keycloak (SPI {@code org.keycloak.authentication.AuthenticatorFactory}). Hérite de la fabrique du formulaire
 * standard : mêmes catégories de référence (mot de passe, clés d'accès) et même exigence (REQUIRED) ; seule s'ajoute la configuration
 * du défi.
 */
public final class FormulaireConnexionAntiRobotFactory extends UsernamePasswordFormFactory {

    public static final String IDENTIFIANT = "pci-formulaire-connexion-anti-robot";

    private final FabriqueGarde fabrique;

    /** Constructeur exigé par le chargeur de services de Keycloak : horloge système et aléatoire cryptographique. */
    public FormulaireConnexionAntiRobotFactory() {
        this(new FabriqueGardeKeycloak(Clock.systemUTC(), new SourceAleatoireSecurisee()));
    }

    FormulaireConnexionAntiRobotFactory(FabriqueGarde fabrique) {
        this.fabrique = fabrique;
    }

    @Override
    public Authenticator create(KeycloakSession session) {
        return new FormulaireConnexionAntiRobot(session, fabrique);
    }

    @Override
    public String getId() {
        return IDENTIFIANT;
    }

    @Override
    public String getDisplayType() {
        return "PCI — Username Password Form with anti-bot challenge";
    }

    @Override
    public String getHelpText() {
        return "Username and password form guarded by an accessible proof-of-work challenge solved by the browser (B.10.19).";
    }

    @Override
    public boolean isConfigurable() {
        return true;
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return List.of(
            new ProviderConfigProperty(FabriqueGardeKeycloak.REGLAGE_BORNE, "Challenge difficulty (max number)",
                "Largest secret number. The browser computes about half as many SHA-256 hashes; "
                    + ParametresDefi.BORNE_PAR_DEFAUT + " takes about half a second on an ordinary workstation. Allowed: "
                    + ParametresDefi.BORNE_MINIMALE + " to " + ParametresDefi.BORNE_MAXIMALE + ".",
                ProviderConfigProperty.INTEGER_TYPE, ParametresDefi.BORNE_PAR_DEFAUT),
            new ProviderConfigProperty(FabriqueGardeKeycloak.REGLAGE_VALIDITE, "Challenge validity (seconds)",
                "Time allowed between the display of the form and its submission. Allowed: "
                    + ParametresDefi.VALIDITE_MINIMALE_SECONDES + " to " + ParametresDefi.VALIDITE_MAXIMALE_SECONDES + ".",
                ProviderConfigProperty.INTEGER_TYPE, ParametresDefi.VALIDITE_PAR_DEFAUT_SECONDES));
    }
}
