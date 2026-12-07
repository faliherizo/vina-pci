package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.BilanReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.IssueLigneReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des rapports de reprise (ST-47), exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface RepriseContrat {

    RepriseRepository reprises();

    RepriseLecture lecture();

    /** Portée choisie par le pilote (ST-52) : depuis 2011, deux agents. */
    PorteeReprise PORTEE = new PorteeReprise(LocalDate.parse("2011-01-01"), Set.of("SARM", "ERV"));

    private static Reprise reprise(LocataireId locataire, String moment) {
        BilanReprise bilan = BilanReprise.de(List.of(IssueLigneReprise.de(2, IssueLigneReprise.Sort.REPRISE),
                IssueLigneReprise.rejetee(4, "integration.reprise.patient-introuvable"), IssueLigneReprise.de(5, IssueLigneReprise.Sort.DOUBLON),
                IssueLigneReprise.rejetee(3, "integration.csv.date-illisible"), IssueLigneReprise.de(6, IssueLigneReprise.Sort.HORS_PROFONDEUR)));
        return new Reprise(new RepriseId(UUID.randomUUID()), locataire, NatureReprise.PORTAGE,
                new Reprise.Chargement(Instant.parse(moment), new Acteur("pilote-1")), PORTEE, bilan);
    }

    @Test
    default void doitRelireLesRapportsDuTenantDuPlusRecentAuPlusAncien() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Reprise ancienne = reprise(locataire, "2026-12-01T10:00:00Z");
        Reprise recente = reprise(locataire, "2026-12-02T10:00:00Z");
        reprises().ajouter(ancienne);
        reprises().ajouter(recente);
        reprises().ajouter(reprise(new LocataireId(UUID.randomUUID()), "2026-12-03T10:00:00Z"));

        // Act
        Page<RepriseVue> page = lecture().reprises(locataire, new Pagination(1, 20));

        // Assert
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).extracting(RepriseVue::id).containsExactly(recente.id().valeur(), ancienne.id().valeur());
        assertThat(page.elements().getFirst()).satisfies(vue -> {
            assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(5, 1, 1, 1, 2));
            assertThat(vue.tauxRejet()).isEqualByComparingTo(new BigDecimal("40"));
            assertThat(vue.nature()).isEqualTo("PORTAGE");
            assertThat(vue.chargeLe()).isEqualTo(Instant.parse("2026-12-02T10:00:00Z"));
        });
    }

    /** ST-52, CA-6 : la portée appliquée est consignée au rapport, agents triés. */
    @Test
    default void doitConserverLaPortee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        reprises().ajouter(reprise(locataire, "2026-12-01T10:00:00Z"));

        // Act
        RepriseVue vue = lecture().reprises(locataire, new Pagination(1, 20)).elements().getFirst();

        // Assert
        assertThat(vue.portee()).isEqualTo(new RepriseVue.Portee(Optional.of(LocalDate.parse("2011-01-01")), List.of("ERV", "SARM")));
    }

    @Test
    default void doitRelireLesLignesRejeteesParNumeroEtPage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Reprise reprise = reprise(locataire, "2026-12-01T10:00:00Z");
        reprises().ajouter(reprise);

        // Act
        Optional<Page<LigneRejeteeVue>> page = lecture().rejets(locataire, reprise.id(), new Pagination(2, 1));

        // Assert
        assertThat(page).hasValueSatisfying(rejets -> {
            assertThat(rejets.total()).isEqualTo(2);
            assertThat(rejets.elements()).containsExactly(new LigneRejeteeVue(4, "integration.reprise.patient-introuvable"));
        });
    }

    @Test
    default void doitTaireLesLignesDUneRepriseDUnAutreTenant() {
        // Arrange
        Reprise reprise = reprise(new LocataireId(UUID.randomUUID()), "2026-12-01T10:00:00Z");
        reprises().ajouter(reprise);

        // Act
        Optional<Page<LigneRejeteeVue>> page = lecture().rejets(new LocataireId(UUID.randomUUID()), reprise.id(),
                new Pagination(1, 20));

        // Assert
        assertThat(page).isEmpty();
    }
}
