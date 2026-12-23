package ca.vinaitsolution.pci.identite.infrastructure.securite.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Catalogue des permissions connues (MT-07) : réunion de celles que déclare chaque module, sans doublon. */
class PermissionsConnuesAdaptateurTest {

    private static ReglesAcces declarant(Set<String> permissions) {
        return new ReglesAcces() {
            @Override
            public void appliquer(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
                // Aucune route : seules les permissions déclarées comptent ici.
            }

            @Override
            public Set<String> permissions() {
                return permissions;
            }
        };
    }

    @Test
    void doitReunirLesPermissionsDeclareesParChaqueModule() {
        // Arrange
        PermissionsConnuesAdaptateur connues = new PermissionsConnuesAdaptateur(List.of(declarant(Set.of("patient.lire", "patient.creer")),
                declarant(Set.of("patient.lire", "alerte.lire")), declarant(Set.of())));

        // Act
        Set<String> permissions = connues.connues();

        // Assert
        assertThat(permissions).containsExactlyInAnyOrder("patient.lire", "patient.creer", "alerte.lire");
    }
}
