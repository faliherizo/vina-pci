package ca.vinaitsolution.pci.audit.doublure;

import ca.vinaitsolution.pci.audit.application.critere.CriteresConsultations;
import ca.vinaitsolution.pci.audit.application.port.ActiviteConsultations;
import ca.vinaitsolution.pci.audit.application.port.ConsultationLecture;
import ca.vinaitsolution.pci.audit.application.vue.ActiviteActeurVue;
import ca.vinaitsolution.pci.audit.application.vue.ConsultationVue;
import ca.vinaitsolution.pci.audit.domaine.entite.ConsultationSensible;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.audit.domaine.valeur.Consultation;
import ca.vinaitsolution.pci.audit.domaine.valeur.ConsultationSensibleId;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du journal des consultations sensibles (MT-09 c, ST-12 a ; ST-70 c), exécuté contre PostgreSQL et SQL Server : ajout seul,
 * lecture de la plus récente à la plus ancienne, filtres par acteur et par jour (fuseau de l'horloge), activité d'un acteur.
 */
public interface ConsultationsContrat {

    LocalDate JOUR = LocalDate.parse("2026-11-12");
    Instant MATIN = Instant.parse("2026-11-12T15:00:00Z");
    Instant SOIR = Instant.parse("2026-11-12T21:00:00Z");
    Instant AVANT_VEILLE = Instant.parse("2026-11-10T15:00:00Z");
    String NATURE = NatureConsultation.DEMASQUAGE_IDENTIFIANT.name();

    ConsultationSensibleRepository journal();

    ConsultationLecture lecture();

    ActiviteConsultations activites();

    @Test
    default void doitListerLesConsultationsDuTenantDeLaPlusRecenteALaPlusAncienne() {
        // Arrange
        LocataireId locataire = journalDeTroisConsultations();

        // Act
        Page<ConsultationVue> page = lecture().lister(locataire, aucunFiltre(), new Pagination(1, 2));

        // Assert
        assertThat(page.elements()).extracting(ConsultationVue::horodatage).containsExactly(SOIR, MATIN);
        assertThat(page.total()).isEqualTo(3);
    }

    @Test
    default void doitFiltrerParActeurEtParJour() {
        // Arrange
        LocataireId locataire = journalDeTroisConsultations();
        CriteresConsultations criteres = new CriteresConsultations(Optional.of("admin-1"), Optional.of(JOUR), Optional.of(JOUR));

        // Act
        Page<ConsultationVue> page = lecture().lister(locataire, criteres, new Pagination(1, 10));

        // Assert
        assertThat(page.elements()).singleElement().satisfies(consultation -> {
            assertThat(consultation.horodatage()).isEqualTo(MATIN);
            assertThat(consultation.motif()).contains("Vérification « urgente »");
            assertThat(consultation.nature()).isEqualTo(NATURE);
        });
    }

    @Test
    default void doitBornerSeparementParLeDernierEtParLePremierJour() {
        // Arrange
        LocataireId locataire = journalDeTroisConsultations();
        CriteresConsultations jusquAuDix = new CriteresConsultations(Optional.empty(), Optional.empty(), Optional.of(LocalDate.parse("2026-11-10")));

        // Act
        Page<ConsultationVue> anciennes = lecture().lister(locataire, jusquAuDix, new Pagination(1, 10));

        // Assert
        assertThat(anciennes.elements()).extracting(ConsultationVue::horodatage).containsExactly(AVANT_VEILLE);
        assertThat(lecture().lister(locataire, new CriteresConsultations(Optional.empty(), Optional.of(JOUR), Optional.empty()),
                new Pagination(1, 10)).elements()).extracting(ConsultationVue::horodatage).containsExactly(SOIR, MATIN);
    }

    @Test
    default void doitMesurerLActiviteDUnActeurDepuisUnInstant() {
        // Arrange
        LocataireId locataire = journalDeTroisConsultations();

        // Act
        ActiviteActeurVue activite = activites().activite(locataire, "admin-1", NATURE, AVANT_VEILLE);

        // Assert
        assertThat(activite.consultations()).isEqualTo(2);
        assertThat(activite.patients()).isEqualTo(1);
        assertThat(activite.premiere()).contains(AVANT_VEILLE);
    }

    @Test
    default void doitRendreUneActiviteNulleSansConsultationNiPourUnAutreTenant() {
        // Arrange
        journalDeTroisConsultations();

        // Act
        ActiviteActeurVue activite = activites().activite(new LocataireId(UUID.randomUUID()), "admin-1", NATURE, AVANT_VEILLE);

        // Assert
        assertThat(activite.consultations()).isZero();
        assertThat(activite.patients()).isZero();
        assertThat(activite.premiere()).isEmpty();
    }

    private LocataireId journalDeTroisConsultations() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        consulter(locataire, "admin-1", patient, AVANT_VEILLE);
        consulter(locataire, "admin-1", patient, MATIN);
        consulter(locataire, "admin-2", UUID.randomUUID(), SOIR);
        consulter(new LocataireId(UUID.randomUUID()), "admin-1", patient, SOIR);
        return locataire;
    }

    private void consulter(LocataireId locataire, String acteur, UUID patient, Instant moment) {
        journal().ajouter(new ConsultationSensible(new ConsultationSensibleId(UUID.randomUUID()), locataire, new Acteur(acteur),
                new Consultation(NatureConsultation.DEMASQUAGE_IDENTIFIANT, patient, UUID.randomUUID(),
                        Optional.of("Vérification « urgente »"), moment)));
    }

    private static CriteresConsultations aucunFiltre() {
        return new CriteresConsultations(Optional.empty(), Optional.empty(), Optional.empty());
    }
}
