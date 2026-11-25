package ca.vinaitsolution.pci.exposition.application;

import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Axe d'intervention publié entre modules (ST-21) : seules les stratégies du code sont admises. */
class AxeInterventionVueTest {

    @Test
    void doitRefuserUnAxeInconnu() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new AxeInterventionVue("SPECIALITE"));
    }

    @Test
    void doitRefuserUnAxeAbsent() {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new AxeInterventionVue(null));
    }
}
