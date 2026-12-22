package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionCasGestionnaire;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionInterventionsGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsMemoire;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Refus de l'attribution par intervention (ST-21, ADR 0033) : formule sans type d'exposition, plafond de cas dépassé. */
class AttributionInterventionsTest {

    private static final LocalDate DEBUT = LocalDate.parse("2026-03-01");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final AttributionInterventionsGestionnaire attribution = new AttributionInterventionsGestionnaire(montage.voisins,
            new VentilationInterventionsMemoire(montage.interventions));

    @Test
    void doitRefuserUneFormuleSansTypeDExposition() {
        // Arrange
        IndicateurVue.FormuleVue formule = formule(Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> attribution.ventiler(locataire, formule, AxeInterventionVue.CHIRURGIEN, periode()))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.DENOMINATEUR_INTERVENTION);
    }

    @Test
    void doitVentilerAuPlafondExactDeCas() {
        // Arrange
        IntStream.range(0, AttributionInterventionsGestionnaire.CAS_MAXIMAUX).forEach(rang -> montage.voisins.cas(new CasListeVue(
                UUID.randomUUID(), UUID.randomUUID(), Optional.of(montage.hull), DEBUT, Optional.of(montage.confirme))));
        IndicateurVue.FormuleVue formule = formule(Optional.of(montage.ventilateur));

        // Act
        AttributionCasGestionnaire.Ventilation ventilation = attribution.ventiler(locataire, formule, AxeInterventionVue.TYPE_CHIRURGIE, periode());

        // Assert
        assertThat(ventilation).isNotNull();
    }

    @Test
    void doitRefuserAuDelaDuPlafondDeCas() {
        // Arrange
        IntStream.rangeClosed(0, AttributionInterventionsGestionnaire.CAS_MAXIMAUX).forEach(rang -> montage.voisins.cas(new CasListeVue(
                UUID.randomUUID(), UUID.randomUUID(), Optional.of(montage.hull), DEBUT, Optional.of(montage.confirme))));
        IndicateurVue.FormuleVue formule = formule(Optional.of(montage.ventilateur));

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> attribution.ventiler(locataire, formule, AxeInterventionVue.TYPE_CHIRURGIE, periode()))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.TROP_DE_CAS);
    }

    private IndicateurVue.FormuleVue formule(Optional<UUID> type) {
        return new IndicateurVue.FormuleVue(montage.programme, List.of(montage.confirme), "EXPOSITION", type, 100);
    }

    private PeriodePresenceVue periode() {
        return new PeriodePresenceVue(montage.hull, DEBUT, DEBUT.plusDays(30));
    }
}
