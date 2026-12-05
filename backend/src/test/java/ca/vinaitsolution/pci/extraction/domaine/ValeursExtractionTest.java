package ca.vinaitsolution.pci.extraction.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.doublure.ExtractionFabrique;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.DureeValidite;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.JetonCleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.PermissionExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Usage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Valeurs du module extraction (ST-45) : libellé, durée, secret, empreinte, forme de la clé, état. */
class ValeursExtractionTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-00000000d3a0"));
    private static final CleExtractionId CLE = new CleExtractionId(UUID.fromString("7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f"));

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void doitRefuserUnLibelleVide(String libelle) {
        // Act & Assert
        assertThatThrownBy(() -> new LibelleCle(libelle)).isInstanceOfSatisfying(ValidationEchouee.class,
                erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("libelle", LibelleCle.INVALIDE)));
    }

    @Test
    void doitRefuserUnLibelleAbsent() {
        // Act & Assert
        assertThatThrownBy(() -> new LibelleCle(null)).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitRefuserUnLibelleTropLong() {
        // Act & Assert
        assertThatThrownBy(() -> new LibelleCle("x".repeat(LibelleCle.LONGUEUR_MAXIMALE + 1))).isInstanceOf(ValidationEchouee.class);
    }

    @Test
    void doitRetirerLesEspacesDuLibelle() {
        // Act
        LibelleCle libelle = new LibelleCle("  " + "x".repeat(LibelleCle.LONGUEUR_MAXIMALE) + " ");

        // Assert
        assertThat(libelle.valeur()).hasSize(LibelleCle.LONGUEUR_MAXIMALE);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, DureeValidite.MAXIMUM + 1})
    void doitRefuserUneDureeHorsBornes(int jours) {
        // Act & Assert
        assertThatThrownBy(() -> new DureeValidite(jours)).isInstanceOfSatisfying(ValidationEchouee.class,
                erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("joursValidite", DureeValidite.INVALIDE)));
    }

    @Test
    void doitCalculerLEcheanceDesBornesEtDuDefaut() {
        // Arrange
        Instant depart = Instant.parse("2026-12-01T00:00:00Z");

        // Act
        Instant echeance = DureeValidite.parDefaut().echeance(depart);

        // Assert
        assertThat(echeance).isEqualTo(Instant.parse("2026-12-31T00:00:00Z"));
        assertThat(new DureeValidite(1).echeance(depart)).isEqualTo(Instant.parse("2026-12-02T00:00:00Z"));
        assertThat(new DureeValidite(DureeValidite.MAXIMUM).jours()).isEqualTo(90);
    }

    @Test
    void doitMasquerLeSecretDansLesTraces() {
        // Act
        String trace = ExtractionFabrique.SECRET + " " + new JetonCleExtraction(LOCATAIRE, CLE, ExtractionFabrique.SECRET);

        // Assert
        assertThat(trace).doesNotContain(ExtractionFabrique.SECRET.valeur()).contains("***").contains(CLE.valeur().toString());
        assertThatThrownBy(() -> new SecretCle("")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doitComparerLesEmpreintes() {
        // Act
        boolean estIdentique = ExtractionFabrique.EMPREINTE.correspond(new EmpreinteSecret(ExtractionFabrique.EMPREINTE.valeur()));

        // Assert
        assertThat(estIdentique).isTrue();
        assertThat(ExtractionFabrique.EMPREINTE.correspond(new EmpreinteSecret("0".repeat(64)))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD"})
    void doitRefuserUneEmpreinteMalFormee(String valeur) {
        // Act & Assert
        assertThatThrownBy(() -> new EmpreinteSecret(valeur)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doitRelireLaCleQuIlAEcrite() {
        // Arrange
        String texte = new JetonCleExtraction(LOCATAIRE, CLE, ExtractionFabrique.SECRET).texte();

        // Act
        Optional<JetonCleExtraction> lu = JetonCleExtraction.lire(texte);

        // Assert
        assertThat(texte).startsWith("pci_ext_0f3c2b1a-0000-4000-8000-00000000d3a0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f.");
        assertThat(lu).get().extracting(JetonCleExtraction::locataire, JetonCleExtraction::cle, JetonCleExtraction::secret)
                .containsExactly(LOCATAIRE, CLE, ExtractionFabrique.SECRET);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "pci_ext_", "pci_ext_0f3c2b1a-0000-4000-8000-00000000d3a0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f",
        "pci_ext_0f3c2b1a-0000-4000-8000-00000000d3a0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f.court",
        "pci_ext_0f3c2b1a-0000-4000-8000-00000000d3a0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f.secret-fictif-de-quarante-trois.caracteres",
        "autre_0f3c2b1a-0000-4000-8000-00000000d3a0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f.secret-fictif-de-quarante-trois-caracteres-x",
        "pci_ext_0F3C2B1A-0000-4000-8000-00000000D3A0_7b1e9c20-1d2a-4c3b-9e4f-5a6b7c8d9e0f.secret-fictif-de-quarante-trois-caracteres-x"})
    void doitIgnorerUnTexteQuiNAPasLaFormeDUneCle(String texte) {
        // Act
        Optional<JetonCleExtraction> lu = JetonCleExtraction.lire(texte);

        // Assert
        assertThat(lu).isEmpty();
    }

    @Test
    void doitRefuserUneEcheanceQuiNeSuitPasLEmission() {
        // Act & Assert
        assertThatThrownBy(() -> new Emission(LOCATAIRE, ExtractionFabrique.ANALYSTE, new LibelleCle("Taux"), ExtractionFabrique.EMISE,
                ExtractionFabrique.EMISE)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doitDonnerLEtatSelonLaRevocationPuisLEcheance() {
        // Arrange
        Instant echeance = ExtractionFabrique.ECHEANCE;

        // Act
        EtatCle avant = EtatCle.de(echeance, Optional.empty(), echeance.minusMillis(1));

        // Assert
        assertThat(avant).isEqualTo(EtatCle.ACTIVE);
        assertThat(EtatCle.de(echeance, Optional.empty(), echeance)).isEqualTo(EtatCle.EXPIREE);
        assertThat(EtatCle.de(echeance, Optional.of(ExtractionFabrique.EMISE), ExtractionFabrique.EMISE)).isEqualTo(EtatCle.REVOQUEE);
    }

    @Test
    void doitPartirDUnUsageNeufEtNommerLaPermission() {
        // Act
        Usage usage = Usage.neuf().utilise(ExtractionFabrique.EMISE).revoque(ExtractionFabrique.ECHEANCE);

        // Assert
        assertThat(usage).isEqualTo(new Usage(Optional.of(ExtractionFabrique.ECHEANCE), Optional.of(ExtractionFabrique.EMISE)));
        assertThat(PermissionExtraction.UTILISER.code()).isEqualTo("extraction.utiliser");
    }
}
