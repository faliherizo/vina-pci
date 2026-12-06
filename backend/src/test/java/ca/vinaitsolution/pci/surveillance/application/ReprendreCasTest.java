package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.commande.ReprendreCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ContexteCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ReprendreCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Reprise d'un cas historique par le module surveillance (ST-49) : patient du tenant d'abord (CA-9), installation par son code et
 * ouverte au début (R-4), correspondances du programme et de l'état (R-5), date (R-6), doublon (R-7), état historique sans décision
 * (R-10), séjour et acquisition comme une déclaration.
 */
class ReprendreCasTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final LocalDate DEBUT = LocalDate.parse("2025-03-14");
    private static final String SYSTEME = "SPI";
    private static final String SYSTEME_TRENTE = "SPI-0123456789-0123456789-ABCD";

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final ReprendreCasGestionnaire reprise = new ReprendreCasGestionnaire(new ContexteCasGestionnaire(memoire, voisins, voisins,
            voisins), memoire, new ReprendreCasGestionnaire.Voisins(catalogues, voisins),
            new ReprendreCasGestionnaire.Outils(UUID::randomUUID, horloge(), new AcquisitionCasGestionnaire(memoire, catalogues)));
    private final UUID hull = UUID.randomUUID();
    private final UUID programme = UUID.randomUUID();
    private final UUID confirme = UUID.randomUUID();
    private final UUID patient = UUID.randomUUID();
    private UUID programmes;
    private UUID etats;

    @BeforeEach
    void configurer() {
        voisins.patient(patient);
        voisins.installation(hull, "HULL", LocalDate.parse("2020-01-01"), Optional.empty());
        voisins.installation(UUID.randomUUID(), "ANCIEN", LocalDate.parse("2020-01-01"), Optional.of(LocalDate.parse("2021-01-01")));
        voisins.installation(UUID.randomUUID(), "NOUVEAU", LocalDate.parse("2026-01-01"), Optional.empty());
        programmes = catalogues.catalogue("programme");
        etats = catalogues.catalogue("etat-cas");
        catalogues.correspondance(programmes, SYSTEME, "BACTERIEMIE", programme);
        catalogues.correspondance(etats, SYSTEME, "CONFIRME", confirme);
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(locataire);
        parametres.designer(Optional.of(new CatalogueRef(programmes)));
        parametres.configurer(parametres.workflow().avecCatalogues(Optional.of(new CatalogueRef(etats)), Optional.empty()));
        parametres.fixerSeuilNosocomial(Optional.of(48));
        memoire.enregistrer(parametres);
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-05");
            }
        };
    }

    private static CasReprisVue.Source source(String installation, String programme, String etat) {
        return new CasReprisVue.Source(SYSTEME, installation, programme, etat);
    }

    private static CasReprisVue cas(UUID patient, CasReprisVue.Source source, LocalDate debut) {
        return new CasReprisVue(patient, source, debut, "pilote-1");
    }

    private IssueRepriseCasVue reprendre(CasReprisVue cas) {
        return reprise.traiter(new ReprendreCasCommande(locataire, cas));
    }

    @Test
    void doitReprendreLeCasDansLEtatTraduitAvecSonOrigine() {
        // Act
        IssueRepriseCasVue issue = reprendre(cas(patient, source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.REPRISE);
        assertThat(memoire.cas()).singleElement().satisfies(cas -> {
            assertThat(cas.identite().patient()).isEqualTo(new PatientRef(patient));
            assertThat(cas.constat()).isEqualTo(new ConstatCas(new ValeurRef(programme), Optional.of(new InstallationRef(hull)), DEBUT,
                    AcquisitionCas.COMMUNAUTAIRE));
            assertThat(cas.suivi()).isEqualTo(new Cas.Suivi(Optional.of(new ValeurRef(confirme)), 0));
            assertThat(cas.signalement()).isEqualTo(new Cas.Signalement(new OrigineCas.Reprise(new Acteur("pilote-1"), SYSTEME),
                    MAINTENANT));
        });
        assertThat(memoire.decisions()).isEmpty();
    }

    @Test
    void doitRattacherLeCasAuSejourEnCoursEtQualifierSonAcquisition() {
        // Arrange
        UUID sejour = catalogues.sejourDe(patient, hull, LocalDateTime.parse("2025-03-01T08:00"));

        // Act
        reprendre(cas(patient, source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT));

        // Assert
        assertThat(memoire.cas()).singleElement().satisfies(cas -> {
            assertThat(cas.constat().sejour()).contains(new SejourRef(sejour));
            assertThat(cas.constat().acquisition()).isEqualTo(AcquisitionCas.NOSOCOMIALE);
        });
    }

    @Test
    void doitRefuserUnPatientInconnuDuTenantAvantToutEcriture() {
        // Arrange
        CasReprisVue inconnu = cas(UUID.randomUUID(), source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT);

        // Act
        Throwable refus = catchThrowable(() -> reprendre(inconnu));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(PatientInconnu.class,
                metier -> assertThat(metier.code()).isEqualTo("surveillance.patient.introuvable"));
        assertThat(memoire.cas()).isEmpty();
    }

    private static Stream<Arguments> lignesFautives() {
        return Stream.of(
                Arguments.of(source("INCONNUE", "BACTERIEMIE", "CONFIRME"), DEBUT,
                        new ErreurChamp("installationId", "surveillance.reprise.installation-inconnue")),
                Arguments.of(source("ANCIEN", "BACTERIEMIE", "CONFIRME"), LocalDate.parse("2021-01-01"),
                        new ErreurChamp("installationId", "surveillance.reprise.installation-fermee")),
                Arguments.of(source("NOUVEAU", "BACTERIEMIE", "CONFIRME"), LocalDate.parse("2025-12-31"),
                        new ErreurChamp("installationId", "surveillance.reprise.installation-fermee")),
                Arguments.of(source("HULL", "GRIPPE", "CONFIRME"), DEBUT,
                        new ErreurChamp("programmeId", "surveillance.reprise.programme-sans-correspondance")),
                Arguments.of(source("HULL", "BACTERIEMIE", "ANNULE"), DEBUT,
                        new ErreurChamp("etatId", "surveillance.reprise.etat-sans-correspondance")),
                Arguments.of(source("HULL", "BACTERIEMIE", "CONFIRME"), LocalDate.parse("2026-12-06"),
                        new ErreurChamp("debut", "surveillance.reprise.debut-futur")));
    }

    /** R-4, R-5, R-6 : chaque défaut de la ligne, sur son champ et avec son code stable. */
    @ParameterizedTest
    @MethodSource("lignesFautives")
    void doitRefuserLaLignePourSonDefaut(CasReprisVue.Source source, LocalDate debut, ErreurChamp attendue) {
        // Arrange
        CasReprisVue fautif = cas(patient, source, debut);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprendre(fautif)).actual()
                .erreurs();

        // Assert
        assertThat(refus).containsExactly(attendue);
        assertThat(memoire.cas()).isEmpty();
    }

    @Test
    void doitReprendreLeDernierJourAvantLaFermetureDeLInstallation() {
        // Act
        IssueRepriseCasVue issue = reprendre(cas(patient, source("ANCIEN", "BACTERIEMIE", "CONFIRME"), LocalDate.parse("2020-12-31")));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.REPRISE);
    }

    @Test
    void doitRendreToutesLesErreursDeLaLigneEnsemble() {
        // Arrange
        CasReprisVue fautif = cas(patient, source("INCONNUE", "GRIPPE", "ANNULE"), LocalDate.parse("2027-01-01"));

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprendre(fautif)).actual()
                .erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("installationId", "surveillance.reprise.installation-inconnue"),
                new ErreurChamp("programmeId", "surveillance.reprise.programme-sans-correspondance"),
                new ErreurChamp("etatId", "surveillance.reprise.etat-sans-correspondance"),
                new ErreurChamp("debut", "surveillance.reprise.debut-futur"));
    }

    /** Mineur 2 de la revue : le module borne lui-même le système source qu'il conserve ({@code cas.repris_de}, 30 caractères). */
    @ParameterizedTest
    @ValueSource(strings = {" ", "SPI-0123456789-0123456789-ABCDE"})
    void doitRefuserUnSystemeSourceVideOuTropLong(String systeme) {
        // Arrange
        CasReprisVue fautif = cas(patient, new CasReprisVue.Source(systeme, "HULL", "BACTERIEMIE", "CONFIRME"), DEBUT);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprendre(fautif)).actual()
                .erreurs();

        // Assert
        assertThat(refus).contains(new ErreurChamp("systemeSource", "surveillance.reprise.systeme-source-invalide"));
        assertThat(memoire.cas()).isEmpty();
    }

    @Test
    void doitReprendreAvecUnSystemeSourceDeTrenteCaracteres() {
        // Arrange
        catalogues.correspondance(programmes, SYSTEME_TRENTE, "BACTERIEMIE", programme);
        catalogues.correspondance(etats, SYSTEME_TRENTE, "CONFIRME", confirme);
        CasReprisVue ligne = cas(patient, new CasReprisVue.Source(SYSTEME_TRENTE, "HULL", "BACTERIEMIE", "CONFIRME"), DEBUT);

        // Act
        IssueRepriseCasVue issue = reprendre(ligne);

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.REPRISE);
    }

    @Test
    void doitNeRienTraduireSansCataloguesDesignes() {
        // Arrange
        memoire.enregistrer(ParametresSurveillance.initiaux(locataire));
        CasReprisVue ligne = cas(patient, source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprendre(ligne)).actual()
                .erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("programmeId", "surveillance.reprise.programme-sans-correspondance"),
                new ErreurChamp("etatId", "surveillance.reprise.etat-sans-correspondance"));
    }

    @Test
    void doitCompterCommeDoublonUnCasDejaPresentDuMemePatientProgrammeEtDebut() {
        // Arrange
        reprendre(cas(patient, source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT));

        // Act
        IssueRepriseCasVue issue = reprendre(cas(patient, source("HULL", "BACTERIEMIE", "CONFIRME"), DEBUT));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.DOUBLON);
        assertThat(memoire.cas()).hasSize(1);
    }
}
