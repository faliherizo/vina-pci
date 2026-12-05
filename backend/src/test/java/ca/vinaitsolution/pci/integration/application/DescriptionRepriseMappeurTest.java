package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.application.mappeur.DescriptionRepriseMappeur;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPortageRepris;
import ca.vinaitsolution.pci.integration.domaine.valeur.ChampPrecautionReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Saisie → description d'un fichier de reprise (ST-47, CA-3) : gabarit par défaut, valeurs du gabarit pour ce qui manque, refus motivés. */
class DescriptionRepriseMappeurTest {

    private static final Map<String, String> COLONNES = Map.of("IDENTIFIANT", "dossier", "AGENT", "germe", "DEBUT", "depuis");

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    void doitRetenirLeGabaritSansDescription() {
        // Act
        DescriptionReprise<ChampPortageRepris> description = DescriptionRepriseMappeur.description(Optional.empty(),
                DescriptionReprise.GABARIT_PORTAGES);

        // Assert
        assertThat(description).isSameAs(DescriptionReprise.GABARIT_PORTAGES);
    }

    @Test
    void doitPrendreLeSeparateurEtLeFormatDuGabaritQuandIlsManquent() {
        // Act
        DescriptionReprise<ChampPortageRepris> description = DescriptionRepriseMappeur.description(Optional.of(
                new SaisieRepriseVue.Description(null, COLONNES, null)), DescriptionReprise.GABARIT_PORTAGES);

        // Assert
        assertThat(description.separateur()).isEqualTo(',');
        assertThat(description.formatDate()).isEqualTo("yyyy-MM-dd");
        assertThat(description.colonne(ChampPortageRepris.AGENT)).contains("germe");
    }

    /** ST-48 : la description saisie prend le séparateur et le format du gabarit de sa nature. */
    @Test
    void doitPrendreLeFormatDuGabaritDesPrecautionsQuandIlManque() {
        // Arrange
        Map<String, String> colonnes = Map.of("IDENTIFIANT", "nam", "INSTALLATION", "site", "TYPE", "isolement", "MOTIF", "raison",
                "DEBUT", "depuis");

        // Act
        DescriptionReprise<ChampPrecautionReprise> description = DescriptionRepriseMappeur.description(Optional.of(
                new SaisieRepriseVue.Description(";", colonnes, null)), DescriptionReprise.GABARIT_PRECAUTIONS);

        // Assert
        assertThat(description.separateur()).isEqualTo(';');
        assertThat(description.formatDate()).isEqualTo("yyyy-MM-dd HH:mm");
        assertThat(description.colonne(ChampPrecautionReprise.INSTALLATION)).contains("site");
    }

    @Test
    void doitRefuserUnSeparateurDePlusieursCaracteres() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> DescriptionRepriseMappeur.description(Optional.of(new SaisieRepriseVue.Description(";;",
                COLONNES, "yyyy-MM-dd")), DescriptionReprise.GABARIT_PORTAGES));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.separateur", "integration.csv.separateur-invalide"));
    }

    @Test
    void doitRefuserUneDonneeInconnue() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> DescriptionRepriseMappeur.description(Optional.of(new SaisieRepriseVue.Description(",",
                Map.of("NAM", "nam"), "yyyy-MM-dd")), DescriptionReprise.GABARIT_PORTAGES));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.csv.champ-inconnu"));
    }

    @Test
    void doitExigerLesColonnesRequisesDUneDescriptionSansColonnes() {
        // Act
        List<ErreurChamp> refus = erreurs(() -> DescriptionRepriseMappeur.description(Optional.of(new SaisieRepriseVue.Description(",",
                null, "yyyy-MM-dd")), DescriptionReprise.GABARIT_PORTAGES));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.reprise.colonne-requise"));
    }
}
