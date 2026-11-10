package ca.vinaitsolution.pci.commun.api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

/** Le cas imprévu (500) ne peut pas être provoqué par l'API sans défaut : il est vérifié ici, directement. */
class TraitementErreursControllerTest {

    @Test
    void doitRepondreUneErreurInterneSansDetailPourUnImprevu() {
        // Arrange
        TraitementErreursController controleur = new TraitementErreursController(new StaticMessageSource());
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        reponse.setHeader("X-Request-Id", "correlation-0001");

        // Act
        ResponseEntity<ProblemDetail> probleme = controleur.autre(new IllegalStateException("détail interne"), reponse);

        // Assert
        assertThat(probleme.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(probleme.getBody().getProperties()).containsEntry("code", "commun.erreur-interne");
        assertThat(probleme.getBody().getDetail()).isNull();
        assertThat(probleme.getBody().getInstance()).hasToString("urn:pci:requete:correlation-0001");
    }
}
