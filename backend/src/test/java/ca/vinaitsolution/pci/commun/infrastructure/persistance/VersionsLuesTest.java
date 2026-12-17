package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR 0069 : la première version lue fonde la décision du geste ; une écriture du même geste la remplace. */
class VersionsLuesTest {

    private static final VersionsLues.Ligne LIGNE = new VersionsLues.Ligne("PrecautionJpa", "p-1");

    private final VersionsLues versions = new VersionsLues();

    @Test
    void doitGarderLaPremiereVersionLue() {
        // Arrange
        versions.noterLecture(LIGNE, 3L);

        // Act
        versions.noterLecture(LIGNE, 4L);

        // Assert
        assertThat(versions.lue(LIGNE)).contains(3L);
    }

    @Test
    void doitRetenirLaVersionProduiteParUneEcriture() {
        // Arrange
        versions.noterLecture(LIGNE, 3L);

        // Act
        versions.noterEcriture(LIGNE, 4L);

        // Assert
        assertThat(versions.lue(LIGNE)).contains(4L);
    }

    @Test
    void doitIgnorerUneLigneJamaisLue() {
        // Act
        boolean lue = versions.lue(LIGNE).isPresent();

        // Assert
        assertThat(lue).isFalse();
    }
}
