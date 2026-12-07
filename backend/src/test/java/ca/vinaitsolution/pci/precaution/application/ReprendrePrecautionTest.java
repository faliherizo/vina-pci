package ca.vinaitsolution.pci.precaution.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.ReprendrePrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ReprendrePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionMemoire;
import ca.vinaitsolution.pci.precaution.doublure.VoisinsPrecautionFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/** Reprise d'une précaution (ST-48) : traduction des codes par correspondance (R-5), dates futures (R-6), valeurs créées (CA-2). */
class ReprendrePrecautionTest {

    private static final LocalDateTime DEBUT = LocalDateTime.parse("2025-03-14T08:30");
    private static final String SPI = "SPI";
    private static final UUID PATIENT_FICTIF = UUID.fromString("00000000-0000-4000-8000-000000000001");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final UUID contact = UUID.randomUUID();
    private final UUID sarm = UUID.randomUUID();
    private final UUID negativation = UUID.randomUUID();
    private final PrecautionMemoire memoire = new PrecautionMemoire();
    private final VoisinsPrecautionFixes voisins = new VoisinsPrecautionFixes();
    private final ReprendrePrecautionGestionnaire gestionnaire = new ReprendrePrecautionGestionnaire(memoire, memoire,
            new ReprendrePrecautionGestionnaire.Voisins(voisins, voisins, voisins), new ReprendrePrecautionGestionnaire.Outils(horloge(),
            UUID::randomUUID));

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-12-05T15:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-05");
            }
        };
    }

    @BeforeEach
    void designerLesCatalogues() {
        UUID types = voisins.catalogue("type-precaution");
        UUID motifs = voisins.catalogue("motif-precaution");
        UUID levees = voisins.catalogue("motif-levee");
        voisins.correspondance(types, SPI, "C", contact);
        voisins.correspondance(motifs, SPI, "S", sarm);
        voisins.correspondance(levees, SPI, "N", negativation);
        voisins.installation(hull, "HULL", true);
        voisins.patient(patient);
        voisins.patient(PATIENT_FICTIF);
        memoire.enregistrer(new ParametresPrecaution(locataire, new ParametresPrecaution.Designation(Optional.of(new CatalogueRef(types)),
                Optional.of(new CatalogueRef(motifs)), Optional.of(new CatalogueRef(levees)))));
    }

    private static PrecautionReprisVue reprise(String type, String motif, LocalDateTime debut, Optional<PrecautionReprisVue.Levee> levee) {
        return new PrecautionReprisVue(PATIENT_FICTIF,
                new PrecautionReprisVue.Source(SPI, "HULL", type, motif), debut, levee);
    }

    private List<ErreurChamp> erreurs(PrecautionReprisVue precaution) {
        return assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, precaution))).actual().erreurs();
    }

    @Test
    void doitCreerLaPrecautionLeveeAvecLesValeursTraduites() {
        // Arrange
        PrecautionReprisVue levee = new PrecautionReprisVue(patient, new PrecautionReprisVue.Source(SPI, "HULL", "C", "S"), DEBUT,
                Optional.of(new PrecautionReprisVue.Levee(DEBUT.plusDays(7), "N")));

        // Act
        IssueReprisePrecautionVue issue = gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, levee));

        // Assert
        assertThat(issue.estDoublon()).isFalse();
        Page<PrecautionVue> page = memoire.precautions(locataire, List.of(new PatientRef(patient)), Optional.empty(), new Pagination(1, 10));
        assertThat(page.elements()).singleElement().satisfies(creee -> {
            assertThat(creee.installationId()).isEqualTo(hull);
            assertThat(creee.typeId()).isEqualTo(contact);
            assertThat(creee.motifId()).isEqualTo(sarm);
            assertThat(creee.debut()).isEqualTo(DEBUT);
            assertThat(creee.levee()).contains(new PrecautionVue.LeveeVue(DEBUT.plusDays(7), negativation));
        });
    }

    @Test
    void doitRefuserLesCodesSansCorrespondanceEtLesDatesFutures() {
        // Arrange
        LocalDateTime demain = LocalDateTime.parse("2026-12-06T00:00");

        // Act
        List<ErreurChamp> refus = erreurs(reprise("X", "Y", demain, Optional.of(new PrecautionReprisVue.Levee(demain.plusDays(1), "Z"))));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("typeId", "precaution.reprise.type-sans-correspondance"),
                new ErreurChamp("motifId", "precaution.reprise.motif-sans-correspondance"),
                new ErreurChamp("motifLevee", "precaution.reprise.motif-levee-sans-correspondance"),
                new ErreurChamp("debut", "precaution.reprise.debut-futur"),
                new ErreurChamp("fin", "precaution.reprise.fin-future"));
    }

    @Test
    void doitAdmettreUnDebutEtUneFinAuJourDeLaReprise() {
        // Arrange
        LocalDateTime ceMatin = LocalDateTime.parse("2026-12-05T06:00");

        // Act
        IssueReprisePrecautionVue issue = gestionnaire.traiter(new ReprendrePrecautionCommande(locataire,
                reprise("C", "S", ceMatin, Optional.of(new PrecautionReprisVue.Levee(ceMatin.plusHours(2), "N")))));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePrecautionVue.REPRISE);
    }

    @Test
    void doitRefuserUneInstallationInconnue() {
        // Arrange
        PrecautionReprisVue ailleurs = new PrecautionReprisVue(patient, new PrecautionReprisVue.Source(SPI, "GATINEAU", "C", "S"), DEBUT,
                Optional.empty());

        // Act
        List<ErreurChamp> refus = erreurs(ailleurs);

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("installationId", "precaution.reprise.installation-inconnue"));
    }

    @Test
    void doitNeRienTraduireSansCatalogueDesigne() {
        // Arrange
        memoire.enregistrer(ParametresPrecaution.initiaux(locataire));

        // Act
        List<ErreurChamp> refus = erreurs(reprise("C", "S", DEBUT, Optional.of(new PrecautionReprisVue.Levee(DEBUT.plusDays(1), "N"))));

        // Assert
        assertThat(refus).extracting(ErreurChamp::code).containsExactly("precaution.reprise.type-sans-correspondance",
                "precaution.reprise.motif-sans-correspondance", "precaution.reprise.motif-levee-sans-correspondance");
    }

    @Test
    void doitDistinguerUnAutreTypeAuMemeDebut() {
        // Arrange
        UUID gouttelettes = UUID.randomUUID();
        UUID types = voisins.catalogue("type-precaution-2");
        voisins.correspondance(types, SPI, "G", gouttelettes);
        gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, reprise("C", "S", DEBUT, Optional.empty())));
        memoire.enregistrer(new ParametresPrecaution(locataire, new ParametresPrecaution.Designation(Optional.of(new CatalogueRef(types)),
                memoire.charger(locataire).designation().motifs(), memoire.charger(locataire).designation().motifsLevee())));

        // Act
        IssueReprisePrecautionVue issue = gestionnaire.traiter(new ReprendrePrecautionCommande(locataire,
                reprise("G", "S", DEBUT, Optional.empty())));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePrecautionVue.REPRISE);
    }

    @Test
    void doitRefuserUnPatientInconnuDuTenantAvantToutEcriture() {
        // Arrange
        PrecautionReprisVue etranger = new PrecautionReprisVue(UUID.randomUUID(), new PrecautionReprisVue.Source(SPI, "HULL", "C", "S"),
                DEBUT, Optional.empty());

        // Act
        Throwable refus = catchThrowable(() -> gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, etranger)));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(PatientInconnu.class,
                metier -> assertThat(metier.code()).isEqualTo("precaution.patient-introuvable"));
        assertThat(memoire.precautions(locataire, List.of(new PatientRef(etranger.patient())), Optional.empty(), new Pagination(1, 10))
                .total()).isZero();
    }

    /** ST-54, CA-4 : la précaution reprise conserve ses notes et son prélèvement, rendus à la lecture. */
    @Test
    void doitConserverLOrigine() {
        // Arrange
        PrecautionReprisVue.Origine origine = new PrecautionReprisVue.Origine(Optional.of("Isolement prolongé"),
                Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF"));
        PrecautionReprisVue precaution = new PrecautionReprisVue(patient, new PrecautionReprisVue.Source(SPI, "HULL", "C", "S"), DEBUT,
                Optional.empty(), origine);

        // Act
        gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, precaution));

        // Assert
        Page<PrecautionVue> page = memoire.precautions(locataire, List.of(new PatientRef(patient)), Optional.empty(), new Pagination(1, 10));
        assertThat(page.elements()).singleElement().extracting(PrecautionVue::origine).isEqualTo(Optional.of(new PrecautionVue.Origine(
                Optional.of("Isolement prolongé"), Optional.of(LocalDate.parse("2025-03-10")), Optional.of("POSITIF"))));
    }

    /** ST-54 : une précaution reprise sans notes ni prélèvement n'a pas d'origine. */
    @Test
    void doitNeConserverAucuneOrigineVide() {
        // Arrange
        PrecautionReprisVue precaution = new PrecautionReprisVue(patient, new PrecautionReprisVue.Source(SPI, "HULL", "C", "S"), DEBUT,
                Optional.empty());

        // Act
        gestionnaire.traiter(new ReprendrePrecautionCommande(locataire, precaution));

        // Assert
        Page<PrecautionVue> page = memoire.precautions(locataire, List.of(new PatientRef(patient)), Optional.empty(), new Pagination(1, 10));
        assertThat(page.elements()).singleElement().extracting(PrecautionVue::origine).isEqualTo(Optional.empty());
    }
}
