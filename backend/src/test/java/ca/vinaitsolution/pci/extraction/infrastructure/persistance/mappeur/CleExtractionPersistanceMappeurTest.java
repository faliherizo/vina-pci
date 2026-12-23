package ca.vinaitsolution.pci.extraction.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Usage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CleExtractionPersistanceMappeurTest {

    private static final Instant EMISE = Instant.parse("2026-11-01T12:00:00Z");

    @Test
    void doitConserverLaRevocationEtLaDerniereUtilisationDUneCleEnregistree() {
        // Arrange
        Usage usage = new Usage(Optional.of(EMISE.plusSeconds(7200)), Optional.of(EMISE.plusSeconds(3600)));
        CleExtraction cle = new CleExtraction(new CleExtractionId(UUID.randomUUID()), new Emission(new LocataireId(UUID.randomUUID()),
                new Acteur("analyste-1"), new LibelleCle("Power BI"), EMISE, EMISE.plusSeconds(86_400)), new EmpreinteSecret("a".repeat(64)),
                usage);

        // Act
        CleExtraction relue = CleExtractionPersistanceMappeur.cle(CleExtractionPersistanceMappeur.ligne(cle));

        // Assert
        assertThat(relue.usage()).isEqualTo(usage);
    }
}
