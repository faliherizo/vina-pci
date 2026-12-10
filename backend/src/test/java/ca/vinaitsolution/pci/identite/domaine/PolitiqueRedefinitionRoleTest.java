package ca.vinaitsolution.pci.identite.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleDetenuParLeDemandeur;
import ca.vinaitsolution.pci.identite.domaine.politique.PolitiqueRedefinitionRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;
import ca.vinaitsolution.pci.identite.doublure.IdentiteFabrique;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

/** Séparation des pouvoirs (ADR 0062) et redéfinition d'un rôle à code constant (ST-69). */
class PolitiqueRedefinitionRoleTest {

    @Test
    void doitAdmettreUnDemandeurQuiNeDetientPasLeRole() {
        // Act & Assert
        assertThatNoException().isThrownBy(() -> PolitiqueRedefinitionRole.verifier(false));
    }

    @Test
    void doitRefuserUnDemandeurQuiDetientLeRole() {
        // Act & Assert
        assertThatExceptionOfType(RoleDetenuParLeDemandeur.class).isThrownBy(() -> PolitiqueRedefinitionRole.verifier(true))
                .extracting(RoleDetenuParLeDemandeur::code).isEqualTo("identite.role.detenu-par-le-demandeur");
    }

    @Test
    void doitRedefinirLeNomEtLesPermissionsSansToucherAuCodeNiAuTenant() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "pilote", "organisation.lire");

        // Act
        Role redefini = role.redefinir(new NomRole("Pilote applicatif"), new PermissionsRole(Set.of("referentiel.lire")));

        // Assert
        assertThat(redefini).extracting(Role::id, Role::locataire, relu -> relu.definition().code())
                .containsExactly(role.id(), role.locataire(), role.definition().code());
        assertThat(redefini.definition().nom().valeur()).isEqualTo("Pilote applicatif");
        assertThat(redefini.permissions().codes()).containsExactly("referentiel.lire");
    }
}
