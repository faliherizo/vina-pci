package ca.vinaitsolution.pci.identite.infrastructure;

import ca.vinaitsolution.pci.identite.infrastructure.aleatoire.adaptateur.GenerateurInvitationAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class GenerateurInvitationAdaptateurTest {

    @Test
    void doitRendreUnCodeDifferentAChaqueFois() {
        // Arrange
        GenerateurInvitationAdaptateur generateur = new GenerateurInvitationAdaptateur();

        // Act
        Set<String> codes = Set.of(generateur.nouveau().reveler(), generateur.nouveau().reveler());

        // Assert
        assertThat(codes).hasSize(2).allMatch(code -> code.length() == 43);
    }
}
