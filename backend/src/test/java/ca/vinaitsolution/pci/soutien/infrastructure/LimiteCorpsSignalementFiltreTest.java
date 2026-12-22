package ca.vinaitsolution.pci.soutien.infrastructure;

import ca.vinaitsolution.pci.soutien.infrastructure.securite.LimiteCorpsSignalementFiltre;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class LimiteCorpsSignalementFiltreTest {

    private static final String SIGNALEMENT = "/api/v1/soutien/billets";
    private static final long CINQ_MIO = 5L * 1024 * 1024;

    private final LimiteCorpsSignalementFiltre filtre = new LimiteCorpsSignalementFiltre();

    private static MockHttpServletRequest requete(String methode, String chemin, long taille) {
        MockHttpServletRequest requete = new MockHttpServletRequest(methode, chemin);
        requete.setContent(new byte[Math.toIntExact(taille)]);
        return requete;
    }

    @Test
    void doitRefuserEn413UnSignalementDontLeCorpsDepasseCinqMio() throws Exception {
        // Arrange
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(requete("POST", SIGNALEMENT, CINQ_MIO + 1), reponse, suite);

        // Assert
        assertThat(reponse.getStatus()).isEqualTo(413);
        assertThat(suite.getRequest()).isNull();
    }

    @Test
    void doitLaisserPasserUnSignalementDeCinqMioExactement() throws Exception {
        // Arrange
        MockHttpServletRequest requete = requete("POST", SIGNALEMENT, CINQ_MIO);
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), suite);

        // Assert
        assertThat(suite.getRequest()).isSameAs(requete);
    }

    @Test
    void doitLaisserLeDomaineRefuserUnSignalementDeCorpsVide() throws Exception {
        // Arrange
        MockHttpServletRequest requete = requete("POST", SIGNALEMENT, 0);
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), suite);

        // Assert
        assertThat(suite.getRequest()).isSameAs(requete);
    }

    @Test
    void doitRefuserEn411UnSignalementSansLongueurAnnoncee() throws Exception {
        // Arrange
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(new MockHttpServletRequest("POST", SIGNALEMENT), reponse, suite);

        // Assert
        assertThat(reponse.getStatus()).isEqualTo(411);
        assertThat(suite.getRequest()).isNull();
    }

    @Test
    void doitIgnorerLaLectureDeLaListeDesBillets() throws Exception {
        // Arrange
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", SIGNALEMENT);
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), suite);

        // Assert
        assertThat(suite.getRequest()).isSameAs(requete);
    }

    @Test
    void doitIgnorerUnePublicationSurUneAutreRoute() throws Exception {
        // Arrange
        MockHttpServletRequest requete = requete("POST", "/api/v1/soutien/billets/1/messages", CINQ_MIO + 1);
        MockFilterChain suite = new MockFilterChain();

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), suite);

        // Assert
        assertThat(suite.getRequest()).isSameAs(requete);
    }
}
