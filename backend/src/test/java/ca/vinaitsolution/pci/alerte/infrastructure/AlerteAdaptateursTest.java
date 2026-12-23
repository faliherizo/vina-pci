package ca.vinaitsolution.pci.alerte.infrastructure;

import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.alerte.doublure.AlerteRepositoryContrat;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du module alerte contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009) ; lectures paginées. */
class AlerteAdaptateursTest extends IntegrationPostgres implements AlerteRepositoryContrat {

    private static final Pagination PREMIERE = new Pagination(1, 20);

    @Autowired
    private PortageRepository portages;

    @Autowired
    private AlerteRepository alertes;

    @Autowired
    private ParametresAlerteRepository parametres;

    @Autowired
    private AlerteLecture lecture;

    @Override
    public PortageRepository portages() {
        return portages;
    }

    @Override
    public AlerteRepository alertes() {
        return alertes;
    }

    @Override
    public ParametresAlerteRepository parametres() {
        return parametres;
    }

    @Override
    public Optional<OriginePortage> origineRelue(Portage portage) {
        return lecture.portages(portage.locataire(), List.of(portage.declaration().patient()), PREMIERE).elements().stream()
                .filter(vue -> vue.id().equals(portage.id().valeur())).findFirst().flatMap(PortageVue::origine)
                .map(origine -> new OriginePortage(origine.notes(), origine.prelevementLe(), origine.resultat()));
    }

    @Test
    void doitFiltrerLaFileParPorteeEtParAccuse() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Portage portage = AlerteFabrique.portage(locataire, new PatientRef(UUID.randomUUID()));
        portages.ajouter(portage);
        Alerte enAttente = AlerteFabrique.alerte(portage, AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30")));
        Alerte accusee = AlerteFabrique.alerte(portage, AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-03T08:30")));
        accusee.accuser(AlerteFabrique.CONSEILLERE);
        alertes.ajouter(enAttente);
        alertes.ajouter(accusee);
        Optional<Set<InstallationRef>> hull = Optional.of(Set.of(AlerteFabrique.HULL));

        // Act
        List<Long> totaux = List.of(total(locataire, Optional.empty(), true), total(locataire, Optional.empty(), false),
                total(locataire, hull, true), total(locataire, hull, false), total(locataire, Optional.of(Set.of()), false));

        // Assert
        assertThat(totaux).containsExactly(1L, 2L, 1L, 2L, 0L);
    }

    @Test
    void doitListerLesPortagesDuPatient() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        Portage leve = AlerteFabrique.portage(locataire, patient);
        leve.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-20")));
        portages.ajouter(leve);
        portages.ajouter(AlerteFabrique.portage(locataire, new PatientRef(UUID.randomUUID())));

        // Act
        Page<PortageVue> page = lecture.portages(locataire, List.of(patient), PREMIERE);

        // Assert
        assertThat(page.elements()).singleElement().satisfies(vue -> {
            assertThat(vue.levee()).get().extracting(PortageVue.Levee::fin).isEqualTo(LocalDate.parse("2026-10-20"));
            assertThat(vue.casId()).isPresent();
            assertThat(vue.declaration().auteur()).isEqualTo("conseillere-1");
            assertThat(vue.origine()).isEmpty();
        });
    }

    @Test
    void doitListerLesPortagesDeTousLesDossiersDonnes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef survivant = new PatientRef(UUID.randomUUID());
        PatientRef absorbe = new PatientRef(UUID.randomUUID());
        portages.ajouter(AlerteFabrique.portage(locataire, survivant));
        portages.ajouter(AlerteFabrique.portage(locataire, absorbe));
        portages.ajouter(AlerteFabrique.portage(locataire, new PatientRef(UUID.randomUUID())));

        // Act
        Page<PortageVue> page = lecture.portages(locataire, List.of(survivant, absorbe), PREMIERE);

        // Assert
        assertThat(page.elements()).extracting(PortageVue::patientId)
                .containsExactlyInAnyOrder(survivant.valeur(), absorbe.valeur());
    }

    @Test
    void doitRendreLaVueDUneAlerteAccusee() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Portage portage = AlerteFabrique.portage(locataire, new PatientRef(UUID.randomUUID()));
        portages.ajouter(portage);
        Alerte alerte = AlerteFabrique.alerte(portage, AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30")));
        alerte.accuser(AlerteFabrique.CONSEILLERE);
        alertes.ajouter(alerte);

        // Act
        Page<AlerteVue> page = lecture.alertes(locataire, new AlerteLecture.FiltreAlertes(Optional.empty(), false), PREMIERE);

        // Assert
        assertThat(page.elements()).singleElement().satisfies(vue -> {
            assertThat(vue.accuse()).get().extracting(AlerteVue.Accuse::auteur).isEqualTo("conseillere-1");
            assertThat(vue.mouvement().installationId()).isEqualTo(AlerteFabrique.HULL.valeur());
            assertThat(vue.origine().agentId()).isEqualTo(AlerteFabrique.EPC.valeur());
        });
    }

    private long total(LocataireId locataire, Optional<Set<InstallationRef>> visibles, boolean estEnAttente) {
        return lecture.alertes(locataire, new AlerteLecture.FiltreAlertes(visibles, estEnAttente), PREMIERE).total();
    }
}
