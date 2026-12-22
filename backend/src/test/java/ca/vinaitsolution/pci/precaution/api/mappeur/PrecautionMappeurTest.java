package ca.vinaitsolution.pci.precaution.api.mappeur;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.precaution.api.dto.OriginePrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.PrecautionReponse;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Précaution reprise d'un système source (ST-49) : son origine (notes, prélèvement, résultat) accompagne la réponse. */
class PrecautionMappeurTest {

    @Test
    void doitRendreLOrigineDUnePrecautionReprise() {
        // Arrange
        PrecautionVue reprise = new PrecautionVue(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                LocalDateTime.parse("2026-03-01T08:00"), Optional.empty(), Optional.of(new PrecautionVue.Origine(Optional.of("Reprise"),
                Optional.of(LocalDate.parse("2026-02-28")), Optional.of("ERV positif"))));

        // Act
        PageReponse<PrecautionReponse> reponse = PrecautionMappeur.precautions(new Page<>(List.of(reprise), 1, 20, 1));

        // Assert
        assertThat(reponse.elements()).singleElement().extracting(PrecautionReponse::origine).isEqualTo(new OriginePrecautionReponse(
                "Reprise", LocalDate.parse("2026-02-28"), "ERV positif"));
    }
}
