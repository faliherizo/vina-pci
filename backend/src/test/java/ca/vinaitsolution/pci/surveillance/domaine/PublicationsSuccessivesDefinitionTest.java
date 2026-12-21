package ca.vinaitsolution.pci.surveillance.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EffetAnterieur;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Publications successives (ST-03, CA-2) : une nouvelle date d'effet se compare à la dernière version publiée, pas à la première. */
class PublicationsSuccessivesDefinitionTest {

    @Test
    void doitRefuserUneDateDEffetAnterieureALaDernierePublication() {
        // Arrange
        Definition definition = SurveillanceFabrique.publiee(new LocataireId(UUID.randomUUID()), "sarm", LocalDate.parse("2026-01-01"));
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        definition.publier(LocalDate.parse("2026-06-01"), SurveillanceFabrique.APPROBATRICE);
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        LocalDate entreLesDeux = LocalDate.parse("2026-03-01");

        // Act & Assert
        assertThatExceptionOfType(EffetAnterieur.class)
                .isThrownBy(() -> definition.publier(entreLesDeux, SurveillanceFabrique.APPROBATRICE));
    }
}
