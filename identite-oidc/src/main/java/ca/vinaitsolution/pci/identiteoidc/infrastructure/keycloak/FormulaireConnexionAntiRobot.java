package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak;

import ca.vinaitsolution.pci.identiteoidc.application.GardeAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.Verdict;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordForm;
import org.keycloak.models.KeycloakSession;

import java.util.Objects;

/**
 * Formulaire « identifiant et mot de passe » de Keycloak, gardé par un défi anti-robot (B.10.19, ADR 0055).
 * Points d'extension de {@link UsernamePasswordForm} (Keycloak 26.8.2) :
 * <ul>
 *   <li>{@code challenge(contexte, donnees)} : premier affichage du formulaire → un défi est présenté ;</li>
 *   <li>{@code validateForm(contexte, donnees)} : soumission → la réponse au défi est contrôlée <b>avant</b> l'identifiant et le mot
 *       de passe ; un nouveau défi est présenté pour le formulaire qui sera réaffiché en cas d'échec, quel qu'il soit.</li>
 * </ul>
 * Un refus du défi n'identifie aucun utilisateur : il ne compte donc pas dans la détection des attaques par force brute (B.8.6).
 */
public final class FormulaireConnexionAntiRobot extends UsernamePasswordForm {

    /** Champ caché du formulaire qui porte le nombre trouvé par le navigateur. */
    public static final String CHAMP_REPONSE = "defiAntiRobot";
    /** Attribut du gabarit {@code login.ftl} du thème « pci ». */
    public static final String ATTRIBUT_DEFI = "defiAntiRobot";
    /** Erreur consignée dans les événements de connexion du royaume. */
    public static final String ERREUR_EVENEMENT = "defi_anti_robot_refuse";

    private final FabriqueGarde fabrique;

    public FormulaireConnexionAntiRobot(KeycloakSession session, FabriqueGarde fabrique) {
        super(session);
        this.fabrique = Objects.requireNonNull(fabrique, "fabrique");
    }

    @Override
    protected Response challenge(AuthenticationFlowContext contexte, MultivaluedMap<String, String> donnees) {
        presenter(contexte, fabrique.pour(contexte));
        return super.challenge(contexte, donnees);
    }

    @Override
    protected boolean validateForm(AuthenticationFlowContext contexte, MultivaluedMap<String, String> donnees) {
        GardeAntiRobot garde = fabrique.pour(contexte);
        Verdict verdict = garde.controler(donnees.getFirst(CHAMP_REPONSE));
        presenter(contexte, garde);
        if (verdict.estAccepte()) {
            return super.validateForm(contexte, donnees);
        }
        contexte.getEvent().error(ERREUR_EVENEMENT);
        contexte.failureChallenge(AuthenticationFlowError.INVALID_CREDENTIALS, challenge(contexte, MessagesDefi.cle(verdict), null));
        return false;
    }

    private static void presenter(AuthenticationFlowContext contexte, GardeAntiRobot garde) {
        contexte.form().setAttribute(ATTRIBUT_DEFI, new VueDefiAntiRobot(garde.presenter()));
    }
}
