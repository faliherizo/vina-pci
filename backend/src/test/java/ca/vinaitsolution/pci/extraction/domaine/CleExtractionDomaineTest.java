package ca.vinaitsolution.pci.extraction.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.doublure.ExtractionFabrique;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionDejaRevoquee;
import ca.vinaitsolution.pci.extraction.domaine.exception.CleExtractionIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Clé d'extraction (ST-45, ADR 0049) : admission, révocation par sa seule propriétaire, échéance. */
class CleExtractionDomaineTest {

    private static final Instant PENDANT = Instant.parse("2026-12-10T09:00:00Z");
    private final CleExtraction cle = ExtractionFabrique.cle(new LocataireId(UUID.randomUUID()));

    @Test
    void doitNaitreActiveSansUsageAvecLaSeuleEmpreinte() {
        // Act
        EmpreinteSecret empreinte = cle.empreinte();

        // Assert
        assertThat(empreinte).isEqualTo(ExtractionFabrique.EMPREINTE);
        assertThat(cle.usage().revoqueeLe()).isEmpty();
        assertThat(cle.usage().derniereUtilisation()).isEmpty();
    }

    @Test
    void doitAdmettreLeBonSecretPendantLaValidite() {
        // Act
        boolean estAdmise = cle.admet(ExtractionFabrique.EMPREINTE, PENDANT);

        // Assert
        assertThat(estAdmise).isTrue();
        assertThat(cle.etat(PENDANT)).isEqualTo(EtatCle.ACTIVE);
    }

    @Test
    void doitRefuserUnAutreSecret() {
        // Act
        boolean estAdmise = cle.admet(new EmpreinteSecret("0".repeat(64)), PENDANT);

        // Assert
        assertThat(estAdmise).isFalse();
    }

    @Test
    void doitRefuserLeBonSecretALEcheance() {
        // Act
        boolean estAdmise = cle.admet(ExtractionFabrique.EMPREINTE, ExtractionFabrique.ECHEANCE);

        // Assert
        assertThat(estAdmise).isFalse();
        assertThat(cle.etat(ExtractionFabrique.ECHEANCE)).isEqualTo(EtatCle.EXPIREE);
    }

    @Test
    void doitRefuserLeBonSecretApresLaRevocation() {
        // Arrange
        cle.revoquer(ExtractionFabrique.ANALYSTE, PENDANT);

        // Act
        boolean estAdmise = cle.admet(ExtractionFabrique.EMPREINTE, PENDANT.plusSeconds(1));

        // Assert
        assertThat(estAdmise).isFalse();
        assertThat(cle.usage().revoqueeLe()).contains(PENDANT);
        assertThat(cle.etat(ExtractionFabrique.ECHEANCE.plusSeconds(1))).isEqualTo(EtatCle.REVOQUEE);
    }

    @Test
    void doitTaireLaCleDUneAutrePersonne() {
        // Act & Assert
        assertThatThrownBy(() -> cle.revoquer(ExtractionFabrique.COLLEGUE, PENDANT)).isInstanceOf(CleExtractionIntrouvable.class)
                .hasMessage(CleExtractionIntrouvable.CODE);
    }

    @Test
    void doitRefuserUneSecondeRevocation() {
        // Arrange
        cle.revoquer(ExtractionFabrique.ANALYSTE, PENDANT);

        // Act & Assert
        assertThatThrownBy(() -> cle.revoquer(ExtractionFabrique.ANALYSTE, PENDANT)).isInstanceOf(CleExtractionDejaRevoquee.class)
                .hasMessage(CleExtractionDejaRevoquee.CODE);
    }

    @Test
    void doitConsignerLaDerniereUtilisationSansToucherALaRevocation() {
        // Act
        cle.consignerUtilisation(PENDANT);

        // Assert
        assertThat(cle.usage().derniereUtilisation()).isEqualTo(Optional.of(PENDANT));
        assertThat(cle.usage().revoqueeLe()).isEmpty();
    }
}
