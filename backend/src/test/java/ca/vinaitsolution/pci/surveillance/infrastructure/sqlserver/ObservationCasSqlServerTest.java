package ca.vinaitsolution.pci.surveillance.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import ca.vinaitsolution.pci.surveillance.application.port.ObservationCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Port publié aux éclosions (ST-06) sur SQL Server (ST-70 d) : cas observés et cas récents d'un programme, filtrés par tenant. */
class ObservationCasSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private CasRepository cas;

    @Autowired
    private ObservationCas observation;

    @Test
    void doitRendreLesCasObservesDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Cas declare = SurveillanceFabrique.declare(locataire);
        cas.ajouter(declare);

        // Act
        List<CasObserveVue> observes = observation.observes(locataire, Set.of(declare.id().valeur(), UUID.randomUUID()));

        // Assert
        assertThat(observes).singleElement().satisfies(vue -> {
            assertThat(vue.patientId()).isEqualTo(declare.identite().patient().valeur());
            assertThat(vue.programmeId()).isEqualTo(declare.constat().programme().valeur());
            assertThat(vue.installationId()).isPresent();
            assertThat(vue.debut()).isEqualTo(LocalDate.parse("2026-03-01"));
        });
        assertThat(observation.observes(new LocataireId(UUID.randomUUID()), Set.of(declare.id().valeur()))).isEmpty();
        assertThat(observation.observes(locataire, Set.of())).isEmpty();
    }

    @Test
    void doitRendreLesCasRecentsDuProgrammeLesPlusRecentsDAbord() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Cas ancien = declare(locataire, SurveillanceFabrique.PROGRAMME, LocalDate.parse("2026-02-01"));
        Cas recent = declare(locataire, SurveillanceFabrique.PROGRAMME, LocalDate.parse("2026-03-05"));
        Cas plusRecent = declare(locataire, SurveillanceFabrique.PROGRAMME, LocalDate.parse("2026-03-06"));
        declare(locataire, new ValeurRef(UUID.randomUUID()), LocalDate.parse("2026-03-06"));

        // Act
        List<CasObserveVue> recents = observation.recents(locataire, Set.of(SurveillanceFabrique.PROGRAMME.valeur()),
                LocalDate.parse("2026-03-01"));

        // Assert
        assertThat(recents).extracting(CasObserveVue::id).containsExactly(plusRecent.id().valeur(), recent.id().valeur());
        assertThat(recents).extracting(CasObserveVue::id).doesNotContain(ancien.id().valeur());
        assertThat(observation.recents(locataire, Set.of(), LocalDate.parse("2026-03-01"))).isEmpty();
    }

    private Cas declare(LocataireId locataire, ValeurRef programme, LocalDate debut) {
        Cas declare = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                new ConstatCas(programme, Optional.empty(), debut), SurveillanceFabrique.AUTEURE, SurveillanceFabrique.SIGNALE_LE);
        cas.ajouter(declare);
        return declare;
    }
}
