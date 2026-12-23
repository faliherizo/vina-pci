package ca.vinaitsolution.pci.locataire.api.mappeur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.locataire.api.dto.LocataireModuleReponse;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireModuleVue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SynthesePlateformeMappeurTest {

    @Test
    void doitRendreLeStatutActifOuSuspenduDeChaqueTenantDuModule() {
        // Arrange
        UUID actif = UUID.randomUUID();
        UUID suspendu = UUID.randomUUID();
        Page<LocataireModuleVue> page = new Page<>(List.of(new LocataireModuleVue(actif, "cisss-o", "CISSS de l'Outaouais", true, true),
                new LocataireModuleVue(suspendu, "essai", "Essai", false, false)), 1, 20, 2);

        // Act
        List<LocataireModuleReponse> reponses = SynthesePlateformeMappeur.page(page).elements();

        // Assert
        assertThat(reponses).containsExactly(new LocataireModuleReponse(actif, "cisss-o", "CISSS de l'Outaouais", "ACTIF", true),
                new LocataireModuleReponse(suspendu, "essai", "Essai", "SUSPENDU", false));
    }
}
