package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcEmisReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CompteOdbcMappeur;
import ca.vinaitsolution.pci.extraction.application.vue.CompteOdbcEmisVue;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-74 : le mot de passe d'un compte ODBC n'apparaît que dans le corps de la réponse, jamais dans une trace. */
class CompteOdbcMappeurTest {

    @Test
    void doitRemettreLeMotDePasseSansJamaisLeTracer() {
        // Arrange
        CompteOdbcEmisVue emis = new CompteOdbcEmisVue("odbc_00000000000000aa", "mot-de-passe-fictif");

        // Act
        CompteOdbcEmisReponse reponse = CompteOdbcMappeur.emis(emis);

        // Assert
        assertThat(reponse.motDePasse()).isEqualTo("mot-de-passe-fictif");
        assertThat(reponse.toString()).doesNotContain("mot-de-passe-fictif").contains("odbc_00000000000000aa");
    }
}
