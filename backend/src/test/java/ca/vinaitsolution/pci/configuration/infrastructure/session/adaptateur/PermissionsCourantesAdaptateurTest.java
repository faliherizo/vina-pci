package ca.vinaitsolution.pci.configuration.infrastructure.session.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionsCourantesAdaptateurTest {

    @Test
    void doitRendreLeSujetDeLUtilisateurCourant() {
        // Arrange
        PermissionsCourantesAdaptateur courantes = new PermissionsCourantesAdaptateur(() -> new Acteur("conseillere-1"));

        // Act
        String sujet = courantes.sujet();

        // Assert
        assertThat(sujet).isEqualTo("conseillere-1");
    }
}
