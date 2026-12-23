package ca.vinaitsolution.pci.mortalite.api;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.mortalite.api.dto.ComplementDecesDemande;
import ca.vinaitsolution.pci.mortalite.api.dto.DecesDemande;
import ca.vinaitsolution.pci.mortalite.api.dto.DecesReponse;
import ca.vinaitsolution.pci.mortalite.api.dto.RapportMortaliteReponse;
import ca.vinaitsolution.pci.mortalite.api.mappeur.DecesMappeur;
import ca.vinaitsolution.pci.mortalite.application.commande.CompleterDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.LigneMortaliteVue;
import ca.vinaitsolution.pci.mortalite.application.vue.RapportMortaliteVue;
import ca.vinaitsolution.pci.mortalite.application.vue.SaisieDecesVue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Réponses du rapport de mortalité (statut de porteur, A.4.8) et masquage de la cause, renseignement de santé (règle 11). */
class DecesMappeurTest {

    private static final String CAUSE = "Choc septique";
    private static final LocalDate JOUR = LocalDate.parse("2026-10-20");

    @Test
    void doitRepondreLesPortagesActifsDuJourDuDeces() {
        // Arrange
        UUID agent = UUID.randomUUID();
        LigneMortaliteVue ligne = new LigneMortaliteVue(deces(), List.of(new LigneMortaliteVue.Portage(agent, JOUR.minusDays(3))),
                List.of(), false);
        RapportMortaliteVue vue = new RapportMortaliteVue(new RapportMortaliteVue.Totaux(1, 0, 1), new Page<>(List.of(ligne), 0, 20, 1));

        // Act
        RapportMortaliteReponse reponse = DecesMappeur.rapport(vue);

        // Assert
        assertThat(reponse.lignes().elements().getFirst().portages())
                .containsExactly(new RapportMortaliteReponse.PortageReponse(agent, JOUR.minusDays(3)));
    }

    @Test
    void doitRepondreLesDiagnosticsDeLaFenetreDuDeces() {
        // Arrange
        UUID cas = UUID.randomUUID();
        UUID programme = UUID.randomUUID();
        LigneMortaliteVue ligne = new LigneMortaliteVue(deces(), List.of(), List.of(new LigneMortaliteVue.Diagnostic(cas, programme,
                JOUR.minusDays(5), true)), true);
        RapportMortaliteVue vue = new RapportMortaliteVue(new RapportMortaliteVue.Totaux(1, 1, 1), new Page<>(List.of(ligne), 0, 20, 1));

        // Act
        RapportMortaliteReponse reponse = DecesMappeur.rapport(vue);

        // Assert
        assertThat(reponse.lignes().elements().getFirst().diagnostics())
                .containsExactly(new RapportMortaliteReponse.DiagnosticReponse(cas, programme, JOUR.minusDays(5), true));
    }

    @ParameterizedTest
    @MethodSource("saisiesEtReponses")
    void doitMasquerLaCauseDansLaRepresentationTextuelle(Object porteur, String attendu) {
        // Act
        String texte = porteur.toString();

        // Assert
        assertThat(texte).isEqualTo(attendu).doesNotContain(CAUSE);
    }

    static Stream<Arguments> saisiesEtReponses() {
        DecesVue vue = deces();
        return Stream.of(
                Arguments.of(new DecesDemande(UUID.randomUUID(), JOUR, CAUSE, "ATTRIBUABLE"), "DecesDemande[***]"),
                Arguments.of(DecesMappeur.deces(vue), "DecesReponse[***]"),
                Arguments.of(vue.constat(), "Constat[***]"),
                Arguments.of(new SaisieDecesVue(Optional.empty(), Optional.of(JOUR), Optional.of(CAUSE), Optional.empty()),
                        "SaisieDecesVue[***]"),
                Arguments.of(new ComplementDecesDemande(CAUSE, "ATTRIBUABLE"), "ComplementDecesDemande[***]"),
                Arguments.of(new CompleterDecesCommande.Saisie(Optional.of(CAUSE), Optional.empty()), "Saisie[***]"),
                Arguments.of(new DecesSignaleVue.Signalement(Optional.of(JOUR), true, Optional.of("20"), Optional.of(CAUSE), Optional.empty()),
                        "Signalement[indique=true, disposition=20, cause=***]"));
    }

    private static DecesVue deces() {
        return new DecesVue(UUID.randomUUID(), UUID.randomUUID(), new DecesVue.Constat(UUID.randomUUID(), JOUR, Optional.of(CAUSE),
                "ATTRIBUABLE"), new DecesVue.Declaration("conseillere-1", Instant.parse("2026-10-21T12:00:00Z")),
                new DecesVue.Origine("SAISIE", Optional.of("SAISIE"), Optional.empty(), Optional.empty()));
    }

    @Test
    void doitConserverLesChampsDeLaReponse() {
        // Arrange
        DecesVue vue = deces();

        // Act
        DecesReponse reponse = DecesMappeur.deces(vue);

        // Assert
        assertThat(reponse.cause()).isEqualTo(CAUSE);
        assertThat(reponse.declarePar()).isEqualTo("conseillere-1");
    }

    @Test
    void doitExposerLaProvenanceDUnDecesRecuSansCause() {
        // Arrange
        Instant recu = Instant.parse("2026-11-03T10:00:00Z");
        DecesVue vue = new DecesVue(UUID.randomUUID(), UUID.randomUUID(), new DecesVue.Constat(UUID.randomUUID(), JOUR, Optional.empty(),
                "INDETERMINEE"), new DecesVue.Declaration("conseillere-1", Instant.parse("2026-10-21T12:00:00Z")),
                new DecesVue.Origine("INTERFACE", Optional.empty(), Optional.of(JOUR.minusDays(1)),
                        Optional.of(new DecesVue.Declaration("hl7:CLINIBASE", recu))));

        // Act
        DecesReponse reponse = DecesMappeur.deces(vue);

        // Assert
        assertThat(reponse.cause()).isNull();
        assertThat(reponse.origine()).isEqualTo(new DecesReponse.OrigineReponse("INTERFACE", null, JOUR.minusDays(1), "hl7:CLINIBASE", recu));
    }

    @Test
    void doitLaisserVideLaModificationDUnDecesSaisi() {
        // Arrange
        DecesVue vue = deces();

        // Act
        DecesReponse.OrigineReponse origine = DecesMappeur.deces(vue).origine();

        // Assert
        assertThat(origine).isEqualTo(new DecesReponse.OrigineReponse("SAISIE", "SAISIE", null, null, null));
    }
}
