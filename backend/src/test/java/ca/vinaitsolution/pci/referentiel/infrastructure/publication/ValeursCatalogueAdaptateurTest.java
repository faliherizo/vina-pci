package ca.vinaitsolution.pci.referentiel.infrastructure.publication;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.infrastructure.publication.adaptateur.ValeursCatalogueAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Port publié des catalogues : les catalogues du tenant sont rendus tels que le référentiel les lit. */
class ValeursCatalogueAdaptateurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));

    @Test
    void doitRendreLesCataloguesDuTenant() {
        // Arrange
        CatalogueLecture lecture = mock(CatalogueLecture.class);
        CatalogueVue catalogue = mock(CatalogueVue.class);
        when(lecture.catalogues(TENANT)).thenReturn(List.of(catalogue));

        // Act
        List<CatalogueVue> catalogues = new ValeursCatalogueAdaptateur(lecture, mock(Horloge.class)).catalogues(TENANT);

        // Assert
        assertThat(catalogues).containsExactly(catalogue);
    }
}
