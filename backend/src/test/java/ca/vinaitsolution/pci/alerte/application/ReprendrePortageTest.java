package ca.vinaitsolution.pci.alerte.application;

import ca.vinaitsolution.pci.alerte.application.commande.ReprendrePortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ReprendrePortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.evenement.PortageSignale;
import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.alerte.doublure.CorrespondancesFixes;
import ca.vinaitsolution.pci.alerte.doublure.PatientsDuTenant;
import ca.vinaitsolution.pci.alerte.infrastructure.publication.adaptateur.RepriseDePortagesAdaptateur;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/** Reprise d'un portage d'un système source (ST-47 : CA-2, CA-4, CA-6 ; R-4 à R-6). */
class ReprendrePortageTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final LocalDate DEBUT = LocalDate.parse("2025-03-14");
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final String SPI = "SPI";
    private static final PortageReprisVue.Origine ORIGINE = new PortageReprisVue.Origine(Optional.of("Porteur connu"),
            Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final AlerteMemoire memoire = new AlerteMemoire();
    private final CorrespondancesFixes correspondances = new CorrespondancesFixes();
    private final PatientsDuTenant patients = new PatientsDuTenant();
    private final List<EvenementDomaine> signales = new ArrayList<>();
    private final ReprendrePortageGestionnaire reprise = new ReprendrePortageGestionnaire(memoire, memoire,
            new ReprendrePortageGestionnaire.Voisins(correspondances, patients),
            new DeclarerPortageGestionnaire.Services(UUID::randomUUID, horloge(), signales::add));
    private final UUID agents = UUID.randomUUID();
    private final UUID motifsFin = UUID.randomUUID();
    private final UUID sarm = UUID.randomUUID();
    private final UUID erv = UUID.randomUUID();
    private final UUID negativation = UUID.randomUUID();
    private final UUID patient = UUID.randomUUID();

    @BeforeEach
    void configurer() {
        patients.inscrit(locataire, patient);
        correspondances.correspondance(agents, SPI, "SARM", sarm);
        correspondances.correspondance(agents, SPI, "ERV", erv);
        correspondances.correspondance(motifsFin, SPI, "NEG", negativation);
        memoire.enregistrer(new ParametresAlerte(locataire, new ParametresAlerte.Designation(Optional.of(new CatalogueRef(agents)),
                Optional.of(new CatalogueRef(motifsFin)))));
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return AUJOURDHUI;
            }
        };
    }

    private PortageReprisVue repris(String agent, LocalDate debut, Optional<PortageReprisVue.Levee> levee) {
        return new PortageReprisVue(patient, new PortageReprisVue.Source(SPI, agent), debut, levee, PILOTE, PortageReprisVue.Origine.AUCUNE);
    }

    private IssueReprisePortageVue reprendre(PortageReprisVue portage) {
        return reprise.traiter(new ReprendrePortageCommande(locataire, portage));
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    void doitCreerUnPortageActifTraduitParLesCorrespondancesEtLeSignaler() {
        // Act
        IssueReprisePortageVue issue = reprendre(repris("SARM", DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.REPRIS);
        assertThat(memoire.portages()).singleElement().satisfies(portage -> {
            assertThat(portage.declaration().agent().valeur()).isEqualTo(sarm);
            assertThat(portage.declaration().debut()).isEqualTo(DEBUT);
            assertThat(portage.declaration().cas()).isEmpty();
            assertThat(portage.declaration().signature().auteur()).isEqualTo(PILOTE);
            assertThat(portage.estActifLe(AUJOURDHUI)).isTrue();
        });
        assertThat(signales).singleElement().isInstanceOfSatisfying(PortageSignale.class, signal ->
                assertThat(signal.mouvement()).isEqualTo(PortageSignale.Mouvement.DEBUT));
    }

    @Test
    void doitCreerUnPortageLeveSansLeSignaler() {
        // Act
        IssueReprisePortageVue issue = reprendre(repris("ERV", DEBUT, Optional.of(new PortageReprisVue.Levee(LocalDate.parse("2025-06-30"),
                "NEG"))));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.REPRIS);
        assertThat(memoire.portages()).singleElement().satisfies(portage -> {
            assertThat(portage.levee()).hasValueSatisfying(levee -> {
                assertThat(levee.fin()).isEqualTo(LocalDate.parse("2025-06-30"));
                assertThat(levee.motif().valeur()).isEqualTo(negativation);
            });
            assertThat(portage.estActifLe(AUJOURDHUI)).isFalse();
        });
        assertThat(signales).isEmpty();
    }

    @Test
    void doitCompterCommeDoublonUnPortageDejaPresentSansRienCreer() {
        // Arrange
        reprendre(repris("SARM", DEBUT, Optional.empty()));

        // Act
        IssueReprisePortageVue issue = reprendre(repris("SARM", DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.DOUBLON);
        assertThat(memoire.portages()).hasSize(1);
    }

    @Test
    void doitReprendreLeMemeAgentAUnAutreDebut() {
        // Arrange
        reprendre(repris("SARM", DEBUT.minusDays(10), Optional.empty()));
        reprendre(repris("ERV", DEBUT, Optional.empty()));

        // Act
        IssueReprisePortageVue issue = reprendre(repris("SARM", DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.REPRIS);
        assertThat(memoire.portages()).hasSize(3);
    }

    @Test
    void doitRendreToutesLesErreursDUnPortageIntraduisible() {
        // Arrange
        PortageReprisVue portage = repris("INCONNU", AUJOURDHUI.plusDays(1), Optional.of(new PortageReprisVue.Levee(
                AUJOURDHUI.plusDays(2), "AUTRE")));

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprendre(portage));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("agent", "alerte.reprise.agent-sans-correspondance"),
                new ErreurChamp("debut", "alerte.portage.debut-futur"), new ErreurChamp("motifFin", "alerte.reprise.motif-sans-correspondance"));
        assertThat(memoire.portages()).isEmpty();
    }

    @Test
    void doitRefuserUnAgentQuandAucunCatalogueNEstDesigne() {
        // Arrange
        memoire.enregistrer(new ParametresAlerte(locataire, ParametresAlerte.Designation.AUCUNE));

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprendre(repris("SARM", DEBUT, Optional.empty())));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("agent", "alerte.reprise.agent-sans-correspondance"));
    }

    @Test
    void doitRefuserUneFinAnterieureAuDebut() {
        // Arrange
        PortageReprisVue portage = repris("SARM", DEBUT, Optional.of(new PortageReprisVue.Levee(DEBUT.minusDays(1), "NEG")));

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprendre(portage));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("fin", "alerte.portage.fin-anterieure"));
        assertThat(memoire.portages()).isEmpty();
    }

    @Test
    void doitDeleguerLePortPublieAuCasDUtilisation() {
        // Arrange
        RepriseDePortagesAdaptateur adaptateur = new RepriseDePortagesAdaptateur(reprise);

        // Act
        IssueReprisePortageVue issue = adaptateur.reprendre(locataire, repris("SARM", DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.REPRIS);
        assertThat(memoire.portages()).hasSize(1);
    }

    @Test
    void doitRefuserUnPatientInconnuDuTenantAvantToutEcriture() {
        // Arrange
        PortageReprisVue etranger = new PortageReprisVue(UUID.randomUUID(), new PortageReprisVue.Source(SPI, "SARM"), DEBUT,
                Optional.empty(), PILOTE, PortageReprisVue.Origine.AUCUNE);

        // Act
        Throwable refus = catchThrowable(() -> reprendre(etranger));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(PatientInconnu.class,
                metier -> assertThat(metier.code()).isEqualTo("alerte.patient.introuvable"));
        assertThat(memoire.portages()).isEmpty();
        assertThat(signales).isEmpty();
    }

    /** ST-54, CA-3 : le portage repris conserve ses notes et son prélèvement d'origine. */
    @Test
    void doitConserverLOrigine() {
        // Arrange
        PortageReprisVue portage = new PortageReprisVue(patient, new PortageReprisVue.Source(SPI, "SARM"), DEBUT, Optional.empty(), PILOTE,
                ORIGINE);

        // Act
        reprendre(portage);

        // Assert
        assertThat(memoire.origine(memoire.portages().getFirst().id())).contains(new OriginePortage(Optional.of("Porteur connu"),
                Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF")));
    }

    /** ST-54, CA-5 : un doublon ne modifie pas l'origine déjà conservée ; un portage sans origine n'en reçoit pas. */
    @Test
    void doitIgnorerLOrigineDUnDoublon() {
        // Arrange
        reprendre(repris("SARM", DEBUT, Optional.empty()));

        // Act
        IssueReprisePortageVue issue = reprendre(new PortageReprisVue(patient, new PortageReprisVue.Source(SPI, "SARM"), DEBUT,
                Optional.empty(), PILOTE, ORIGINE));

        // Assert
        assertThat(issue.estDoublon()).isTrue();
        assertThat(memoire.origine(memoire.portages().getFirst().id())).isEmpty();
    }
}
