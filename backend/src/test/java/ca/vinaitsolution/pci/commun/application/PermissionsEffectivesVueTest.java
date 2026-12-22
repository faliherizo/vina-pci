package ca.vinaitsolution.pci.commun.application;

import ca.vinaitsolution.pci.commun.application.vue.PermissionsEffectivesVue;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Aucune permission : ni sur tout le tenant, ni sur une installation (refus par défaut). */
class PermissionsEffectivesVueTest {

    @Test
    void doitNAccorderAucunePermission() {
        // Act
        PermissionsEffectivesVue aucune = PermissionsEffectivesVue.aucune();

        // Assert
        assertThat(aucune.toutLeTenant()).isEmpty();
        assertThat(aucune.parInstallation()).isEmpty();
    }
}
