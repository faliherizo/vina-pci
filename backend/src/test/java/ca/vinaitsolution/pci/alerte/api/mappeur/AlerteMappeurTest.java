package ca.vinaitsolution.pci.alerte.api.mappeur;

import ca.vinaitsolution.pci.alerte.api.dto.OriginePortageReponse;
import ca.vinaitsolution.pci.alerte.api.dto.PortageReponse;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Portage repris d'un système source (ST-49) : son origine (notes, prélèvement, résultat) accompagne la réponse. */
class AlerteMappeurTest {

    @Test
    void doitRendreLOrigineDUnPortageRepris() {
        // Arrange
        PortageVue repris = new PortageVue(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), LocalDate.parse("2026-03-01"),
                Optional.empty(), new PortageVue.Declaration("reprise", Instant.parse("2026-03-02T10:00:00Z")), Optional.empty(),
                Optional.of(new PortageVue.Origine(Optional.of("Repris du système source"), Optional.of(LocalDate.parse("2026-02-28")),
                        Optional.of("SARM positif"))));

        // Act
        PageReponse<PortageReponse> reponse = AlerteMappeur.portages(new Page<>(List.of(repris), 1, 20, 1));

        // Assert
        assertThat(reponse.elements()).singleElement().extracting(PortageReponse::origine).isEqualTo(new OriginePortageReponse(
                "Repris du système source", LocalDate.parse("2026-02-28"), "SARM positif"));
    }
}
