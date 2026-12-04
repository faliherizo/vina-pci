package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.surveillance.application.vue.JeuReferenceVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.jeu.adaptateur.JeuDefinitionsReferenceAdaptateur;
import ca.vinaitsolution.pci.surveillance.infrastructure.proprietes.ProprietesJeuReference;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import tools.jackson.databind.json.JsonMapper;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** ST-31, R-1 : le jeu livré est lu au démarrage ; aucun emplacement : aucun jeu ; un jeu illisible empêche le démarrage. */
class JeuDefinitionsReferenceAdaptateurTest {

    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void doitLireLeJeuLivreParDefaut() {
        // Arrange
        ProprietesJeuReference proprietes = new ProprietesJeuReference(null);

        // Act
        Optional<JeuReferenceVue> jeu = new JeuDefinitionsReferenceAdaptateur(proprietes, new DefaultResourceLoader(), json).courant();

        // Assert
        assertThat(jeu).get().satisfies(lu -> {
            assertThat(lu.revision()).isEqualTo("exemple-2026-12");
            assertThat(lu.definitions()).extracting(JeuReferenceVue.Definition::code)
                    .containsExactly("bacteriemie-sarm-nosocomiale", "dacd-nosocomiale", "colonisation-erv");
            assertThat(lu.definitions().getFirst().criteres()).containsExactly(
                    new JeuReferenceVue.Critere("ORGANISME", List.of("SARM"), Optional.empty(), Optional.empty()),
                    new JeuReferenceVue.Critere("SPECIMEN", List.of("HEMOCULTURE"), Optional.empty(), Optional.empty()),
                    new JeuReferenceVue.Critere("DELAI_ADMISSION", List.of(), Optional.of(48), Optional.empty()));
        });
    }

    @Test
    void doitNeProposerAucunJeuSansEmplacement() {
        // Arrange
        ProprietesJeuReference proprietes = new ProprietesJeuReference("  ");

        // Act
        Optional<JeuReferenceVue> jeu = new JeuDefinitionsReferenceAdaptateur(proprietes, new DefaultResourceLoader(), json).courant();

        // Assert
        assertThat(jeu).isEmpty();
    }

    @Test
    void doitEmpecherLeDemarrageAvecUnJeuIntrouvable() {
        // Arrange
        ProprietesJeuReference proprietes = new ProprietesJeuReference("classpath:surveillance/absent.json");

        // Act & Assert
        assertThatThrownBy(() -> new JeuDefinitionsReferenceAdaptateur(proprietes, new DefaultResourceLoader(), json))
                .isInstanceOf(UncheckedIOException.class).hasMessageContaining("absent.json");
    }
}
