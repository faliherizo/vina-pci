package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.doublure.HorlogeReglable;
import ca.vinaitsolution.pci.identiteoidc.infrastructure.config.FabriqueGardeKeycloak;
import ca.vinaitsolution.pci.identiteoidc.doublure.SessionAuthentificationEnMemoire;
import ca.vinaitsolution.pci.identiteoidc.doublure.SourceAleatoireScriptee;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.authenticators.browser.AbstractUsernameFormAuthenticator;
import org.keycloak.common.Profile;
import org.keycloak.events.EventBuilder;
import org.keycloak.forms.login.LoginFormsProvider;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.utils.FormMessage;
import org.keycloak.sessions.AuthenticationSessionModel;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Formulaire gardé, exercé à travers les points d'extension de {@code UsernamePasswordForm} de Keycloak 26.8.2, sur des doublures
 * des interfaces Keycloak (contexte du flux, formulaire, session d'authentification dont les notes vivent en mémoire).
 */
class FormulaireConnexionAntiRobotTest {

    private static final int PREMIER_SECRET = 4_242;
    private static final int SECOND_SECRET = 777;

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final AuthenticationSessionModel sessionAuthentification = SessionAuthentificationEnMemoire.creer();
    private final LoginFormsProvider formulaire = mock(LoginFormsProvider.class, RETURNS_SELF);
    private final EventBuilder evenement = mock(EventBuilder.class, RETURNS_SELF);
    private final AuthenticationFlowContext contexte = mock(AuthenticationFlowContext.class, RETURNS_DEEP_STUBS);
    private final Response page = mock(Response.class);
    private FormulaireConnexionAntiRobot authentificateur;

    @BeforeAll
    static void initialiserLesFonctionsDeKeycloak() {
        Profile.defaults();
    }

    @BeforeEach
    void preparer() {
        KeycloakSession session = mock(KeycloakSession.class, RETURNS_DEEP_STUBS);
        when(contexte.form()).thenReturn(formulaire);
        when(contexte.getEvent()).thenReturn(evenement);
        when(contexte.getAuthenticationSession()).thenReturn(sessionAuthentification);
        when(contexte.getAuthenticatorConfig()).thenReturn(null);
        when(contexte.getUser()).thenReturn(null);
        when(contexte.getSession()).thenReturn(session);
        AuthenticationExecutionModel execution = new AuthenticationExecutionModel();
        execution.setId("execution-formulaire");
        when(contexte.getExecution()).thenReturn(execution);
        when(formulaire.createLoginUsernamePassword()).thenReturn(page);
        FabriqueGarde fabrique = new FabriqueGardeKeycloak(horloge, new SourceAleatoireScriptee(PREMIER_SECRET, SECOND_SECRET));
        authentificateur = new FormulaireConnexionAntiRobot(session, fabrique);
    }

    private static MultivaluedMap<String, String> soumission(String reponse) {
        MultivaluedMap<String, String> donnees = new MultivaluedHashMap<>();
        if (reponse != null) {
            donnees.add(FormulaireConnexionAntiRobot.CHAMP_REPONSE, reponse);
        }
        return donnees;
    }

    private List<VueDefiAntiRobot> defisPresentes() {
        ArgumentCaptor<Object> vues = ArgumentCaptor.forClass(Object.class);
        verify(formulaire, atLeastOnce()).setAttribute(eq(FormulaireConnexionAntiRobot.ATTRIBUT_DEFI), vues.capture());
        return vues.getAllValues().stream().map(VueDefiAntiRobot.class::cast).toList();
    }

    @Test
    void doitPresenterUnDefiAuPremierAffichageDuFormulaire() {
        // Arrange
        // Act
        authentificateur.authenticate(contexte);

        // Assert
        verify(contexte).challenge(page);
        VueDefiAntiRobot vue = defisPresentes().getFirst();
        assertThat(vue.getSel()).isEqualTo(sessionAuthentification.getAuthNote(RegistreDefiNotesSession.NOTE_SEL));
        assertThat(vue.getBorne()).isEqualTo("100000");
    }

    @Test
    void doitVerifierLIdentifiantEtLeMotDePasseQuandLeDefiEstResolu() {
        // Arrange
        authentificateur.authenticate(contexte);

        // Act
        boolean valide = authentificateur.validateForm(contexte, soumission(Integer.toString(PREMIER_SECRET)));

        // Assert
        assertThat(valide).isFalse();
        verify(contexte).clearUser();
        verify(contexte).failureChallenge(eq(AuthenticationFlowError.INVALID_USER), any());
        verify(evenement, never()).error(FormulaireConnexionAntiRobot.ERREUR_EVENEMENT);
    }

    @Test
    void doitRefuserUneReponseFausseSansVerifierLeMotDePasse() {
        // Arrange
        authentificateur.authenticate(contexte);

        // Act
        boolean valide = authentificateur.validateForm(contexte, soumission("1"));

        // Assert
        assertThat(valide).isFalse();
        verify(contexte, never()).clearUser();
        verify(evenement).error(FormulaireConnexionAntiRobot.ERREUR_EVENEMENT);
        verify(contexte).forceChallenge(page);
        verify(formulaire).setError(MessagesDefi.REFUSE);
    }

    @Test
    void doitRefuserLeDefiSansJamaisImputerDEchecALaDetectionDesAttaquesParForceBrute() {
        // Arrange
        authentificateur.authenticate(contexte);
        sessionAuthentification.setAuthNote(AbstractUsernameFormAuthenticator.ATTEMPTED_USERNAME, "victime");

        // Act
        authentificateur.validateForm(contexte, soumission(null));

        // Assert
        verify(contexte, never()).failureChallenge(any(), any());
        verify(contexte, never()).failure(any());
        verify(contexte, never()).failure(any(), any());
        verify(contexte).forceChallenge(page);
    }

    @Test
    void doitRefuserUneSoumissionSansReponseAvecLeMessageDActiverJavaScript() {
        // Arrange
        authentificateur.authenticate(contexte);

        // Act
        boolean valide = authentificateur.validateForm(contexte, soumission(null));

        // Assert
        assertThat(valide).isFalse();
        verify(contexte, never()).clearUser();
        verify(formulaire).setError(MessagesDefi.MANQUANT);
    }

    @Test
    void doitRefuserUnDefiEchu() {
        // Arrange
        authentificateur.authenticate(contexte);
        horloge.avancer(Duration.ofSeconds(601));

        // Act
        boolean valide = authentificateur.validateForm(contexte, soumission(Integer.toString(PREMIER_SECRET)));

        // Assert
        assertThat(valide).isFalse();
        verify(formulaire).setError(MessagesDefi.ECHU);
    }

    @Test
    void doitRefuserLeRejeuDUneReponseDejaUtilisee() {
        // Arrange
        authentificateur.authenticate(contexte);
        authentificateur.validateForm(contexte, soumission(Integer.toString(PREMIER_SECRET)));

        // Act
        boolean rejeu = authentificateur.validateForm(contexte, soumission(Integer.toString(PREMIER_SECRET)));

        // Assert
        assertThat(rejeu).isFalse();
        verify(formulaire).setError(MessagesDefi.REFUSE);
        verify(contexte, times(1)).clearUser();
    }

    @Test
    void doitPresenterUnNouveauDefiAuFormulaireReaffiche() {
        // Arrange
        authentificateur.authenticate(contexte);

        // Act
        authentificateur.validateForm(contexte, soumission("1"));

        // Assert
        List<VueDefiAntiRobot> vues = defisPresentes();
        assertThat(vues).hasSize(2);
        assertThat(vues.get(1).getSel()).isNotEqualTo(vues.get(0).getSel());
        assertThat(vues.get(1).getSel()).isEqualTo(sessionAuthentification.getAuthNote(RegistreDefiNotesSession.NOTE_SEL));
    }

    @Test
    void doitAfficherLeRefusDuDefiEnMessageGeneralEtNonSurUnChamp() {
        // Arrange
        authentificateur.authenticate(contexte);

        // Act
        authentificateur.validateForm(contexte, soumission("1"));

        // Assert
        verify(formulaire, never()).addError(any(FormMessage.class));
    }

    @Test
    void doitExigerUneFabriqueDeGarde() {
        // Arrange
        KeycloakSession session = mock(KeycloakSession.class);

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new FormulaireConnexionAntiRobot(session, null));
    }
}
