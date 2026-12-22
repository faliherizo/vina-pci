package ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Ligne de permission d'un rôle : identité par tenant et permission, pour que l'ensemble des permissions d'un rôle soit sans doublon. */
class PermissionRoleJpaTest {

    private static final UUID TENANT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID AUTRE_TENANT = UUID.fromString("00000000-0000-4000-8000-000000000002");

    @Test
    void doitConfondreDeuxLignesDuMemeTenantEtDeLaMemePermission() {
        // Arrange
        PermissionRoleJpa ligne = new PermissionRoleJpa(TENANT, "patient.lire");

        // Act
        Set<PermissionRoleJpa> lignes = Set.of(ligne, new PermissionRoleJpa(TENANT, "alerte.lire"));

        // Assert
        assertThat(lignes).contains(new PermissionRoleJpa(TENANT, "patient.lire"));
        assertThat(ligne).isEqualTo(new PermissionRoleJpa(TENANT, "patient.lire"))
                .hasSameHashCodeAs(new PermissionRoleJpa(TENANT, "patient.lire"));
    }

    @Test
    void doitDistinguerUnAutreTenantUneAutrePermissionOuUnAutreType() {
        // Arrange
        PermissionRoleJpa ligne = new PermissionRoleJpa(TENANT, "patient.lire");

        // Act
        Set<PermissionRoleJpa> lignes = Set.of(ligne);

        // Assert
        assertThat(lignes).doesNotContain(new PermissionRoleJpa(AUTRE_TENANT, "patient.lire"), new PermissionRoleJpa(TENANT, "alerte.lire"));
        assertThat(ligne).isNotEqualTo(new PermissionRoleJpa(AUTRE_TENANT, "patient.lire"))
                .isNotEqualTo(new PermissionRoleJpa(TENANT, "alerte.lire")).isNotEqualTo("patient.lire");
        assertThat(ligne.hashCode()).isNotEqualTo(new PermissionRoleJpa(TENANT, "alerte.lire").hashCode());
    }
}
