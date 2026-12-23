package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantEnClairVue;
import ca.vinaitsolution.pci.portabilite.support.TenantExporte;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Port publié des identifiants en clair (MT-09 a, ADR 0016) : lots ordonnés, reprise après le dernier lu, valeur absente du toString. */
class IdentifiantsEnClairAdaptateurTest extends IntegrationPostgres {

    @Autowired
    private IdentifiantsEnClair identifiants;

    @Test
    void doitRendreLesValeursEnClairParLotEtReprendreApresLeDernier() throws Exception {
        // Arrange
        UUID locataire = UUID.randomUUID();
        TenantExporte.preparer(mvc, locataire, "LOTS85041299");
        List<IdentifiantEnClairVue> premier = identifiants.suivants(new LocataireId(locataire), Optional.empty(), 1);

        // Act
        List<IdentifiantEnClairVue> suivant = identifiants.suivants(new LocataireId(locataire), Optional.of(premier.getFirst().id()), 1);

        // Assert
        assertThat(premier).singleElement().satisfies(identifiant -> {
            assertThat(identifiant.valeur()).isEqualTo("LOTS85041299");
            assertThat(identifiant.installationId()).isEmpty();
            assertThat(identifiant.creeLe()).isNotNull();
            assertThat(identifiant.toString()).doesNotContain("LOTS85041299").contains("***");
        });
        assertThat(suivant).isEmpty();
    }

    @Test
    void doitRefuserUnLotHorsBornes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> identifiants.suivants(locataire, Optional.empty(), IdentifiantsEnClair.LOT_MAXIMAL + 1));
    }

    @Test
    void doitRefuserUnLotVide() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> identifiants.suivants(locataire, Optional.empty(), 0));
    }

    @Test
    void doitAccepterUnLotDeTailleMaximale() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());

        // Act
        List<IdentifiantEnClairVue> lot = identifiants.suivants(locataire, Optional.empty(), IdentifiantsEnClair.LOT_MAXIMAL);

        // Assert
        assertThat(lot).isEmpty();
    }
}
