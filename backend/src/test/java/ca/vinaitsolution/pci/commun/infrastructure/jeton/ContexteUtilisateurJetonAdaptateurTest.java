package ca.vinaitsolution.pci.commun.infrastructure.jeton;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.infrastructure.jeton.adaptateur.ContexteUtilisateurJetonAdaptateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** L'acteur d'une requête est le sujet du jeton, identifiant stable du fournisseur d'identité. */
class ContexteUtilisateurJetonAdaptateurTest {

    @AfterEach
    void oublierLaSession() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doitPrendreLeSujetDuJetonPourActeur() {
        // Arrange
        Jwt jwt = Jwt.withTokenValue("jeton").header("alg", "none").subject("sujet-42").claim("locataire", "t-1").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, List.of()));

        // Act
        Acteur acteur = new ContexteUtilisateurJetonAdaptateur().acteur();

        // Assert
        assertThat(acteur).isEqualTo(new Acteur("sujet-42"));
    }
}
