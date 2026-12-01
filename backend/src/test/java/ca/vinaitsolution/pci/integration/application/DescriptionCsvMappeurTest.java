package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionCsvMappeur;
import ca.vinaitsolution.pci.integration.application.vue.SaisieCsvVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampCsv;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionCsv;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Saisie d'une description de CSV (ST-29) : valeurs par défaut, séparateur d'un caractère, champ inconnu refusé. */
class DescriptionCsvMappeurTest {

    private static final Map<String, String> COLONNES = Map.of("EVENEMENT", "e", "MOMENT", "m", "DOSSIER", "d", "VISITE", "v");

    @Test
    void doitPrendreLesValeursParDefaut() {
        // Act
        DescriptionCsv description = DescriptionCsvMappeur.description(new SaisieCsvVue(null, COLONNES, null, null, null));

        // Assert
        assertThat(description.separateur()).isEqualTo(',');
        assertThat(description.formats()).isEqualTo(new DescriptionCsv.Formats("yyyy-MM-dd HH:mm", "yyyy-MM-dd"));
        assertThat(description.colonne(ChampCsv.VISITE)).contains("v");
    }

    @Test
    void doitRefuserUnSeparateurDePlusieursCaracteres() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> DescriptionCsvMappeur.description(new SaisieCsvVue(";;", COLONNES, Map.of(), "yyyy", "yyyy")))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("description.separateur", "integration.csv.separateur-invalide")));
    }

    @Test
    void doitRefuserUnChampInconnu() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> DescriptionCsvMappeur.description(new SaisieCsvVue("\t", Map.of("AUTRE", "x"), null, null, null)))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("description.colonnes", "integration.csv.champ-inconnu")));
    }
}
