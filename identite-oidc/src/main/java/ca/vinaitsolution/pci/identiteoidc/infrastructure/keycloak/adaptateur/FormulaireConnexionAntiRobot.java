package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire.GardeAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;

import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.authenticators.browser.UsernamePasswordForm;
import org.keycloak.models.KeycloakSession;

import java.util.Objects;

/**
 * Formulaire « identifiant et mot de passe » de Keycloak, gardé par un défi anti-robot (B.10.19, ADR 0055).
 * Points d'extension de {@link UsernamePasswordForm} (Keycloak 26.8.2) :
 * <ul>
 *   <li>{@code challenge(contexte, donnees)} : premier affichage du formulaire → un défi est présenté ;</li>
 *   <li>{@code validateForm(contexte, donnees)} : soumission → la réponse au défi est contrôlée <b>avant</b> l'identifiant et le mot
 *       de passe ;</li>
 *   <li>{@code challenge(contexte, erreur, champ)} : tout réaffichage sur échec (défi refusé, compte inconnu, mauvais mot de passe,
 *       compte verrouillé) → un nouveau défi est présenté.</li>
 * </ul>
 * Un refus du défi est rendu par {@code forceChallenge} et non {@code failureChallenge} : dans Keycloak 26.8.2, un
 * {@code FAILURE_CHALLENGE} passe par {@code AuthenticationProcessor.logFailure}, qui retrouve le compte par la note
 * {@code ATTEMPTED_USERNAME} d'un essai précédent et l'impute à la détection des attaques par force brute. Sans cette précaution,
 * un robot qui aurait résolu un seul défi pourrait ensuite verrouiller ce compte (B.8.6) par des soumissions sans calcul.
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
        presenter(contexte);
        return super.challenge(contexte, donnees);
    }

    @Override
    protected Response challenge(AuthenticationFlowContext contexte, String erreur, String champ) {
        presenter(contexte);
        return super.challenge(contexte, erreur, champ);
    }

    @Override
    protected boolean validateForm(AuthenticationFlowContext contexte, MultivaluedMap<String, String> donnees) {
        Verdict verdict = fabrique.pour(contexte).controler(donnees.getFirst(CHAMP_REPONSE));
        if (verdict.estAccepte()) {
            return super.validateForm(contexte, donnees);
        }
        contexte.getEvent().error(ERREUR_EVENEMENT);
        contexte.forceChallenge(challenge(contexte, MessagesDefi.cle(verdict), null));
        return false;
    }

    private void presenter(AuthenticationFlowContext contexte) {
        GardeAntiRobot garde = fabrique.pour(contexte);
        contexte.form().setAttribute(ATTRIBUT_DEFI, new VueDefiAntiRobot(garde.presenter()));
    }
}
