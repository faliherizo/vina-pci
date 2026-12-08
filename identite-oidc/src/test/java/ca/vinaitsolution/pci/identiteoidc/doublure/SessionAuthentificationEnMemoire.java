package ca.vinaitsolution.pci.identiteoidc.doublure;

import org.keycloak.sessions.AuthenticationSessionModel;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Session d'authentification Keycloak dont les notes vivent dans une table en mémoire (le reste de l'interface est inerte). */
public final class SessionAuthentificationEnMemoire {

    private SessionAuthentificationEnMemoire() {
    }

    public static AuthenticationSessionModel creer() {
        Map<String, String> notes = new HashMap<>();
        AuthenticationSessionModel session = mock(AuthenticationSessionModel.class);
        doAnswer(appel -> notes.put(appel.getArgument(0), appel.getArgument(1))).when(session).setAuthNote(anyString(), anyString());
        doAnswer(appel -> notes.remove(appel.getArgument(0))).when(session).removeAuthNote(anyString());
        when(session.getAuthNote(anyString())).thenAnswer(appel -> notes.get(appel.getArgument(0)));
        return session;
    }
}
