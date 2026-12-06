package ca.vinaitsolution.pci.eclosion.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.ReprendreEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ReprendreEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.eclosion.doublure.EclosionMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Reprise d'une éclosion historique par le module eclosion (ST-50) : traduction par les correspondances (CA-4, R-5), installations du
 * tenant ouvertes pendant l'éclosion (R-4), contrôles du module (R-6), doublon et numéro libre (R-7), état historique (R-10).
 */
class ReprendreEclosionTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-05");
    private static final LocalDate DEBUT = LocalDate.parse("2026-10-01");
    private static final String SPI = "SPI";

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final EclosionMemoire memoire = new EclosionMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes installations = new VoisinsCasFixes();
    private final ReprendreEclosionGestionnaire reprise = new ReprendreEclosionGestionnaire(memoire, memoire,
            new ReprendreEclosionGestionnaire.Voisins(catalogues, installations),
            new ReprendreEclosionGestionnaire.Outils(() -> UUID.fromString("00000000-0000-4000-8000-0000000050e1"), horloge()));
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID courteDuree = UUID.randomUUID();
    private final UUID norovirus = UUID.randomUUID();
    private final UUID isolement = UUID.randomUUID();
    private final UUID cohorte = UUID.randomUUID();

    @BeforeEach
    void configurer() {
        installations.installation(hull, "HULL", LocalDate.parse("2020-01-01"), Optional.empty());
        installations.installation(gatineau, "GATINEAU", LocalDate.parse("2020-01-01"), Optional.of(LocalDate.parse("2026-10-15")));
        installations.installation(UUID.randomUUID(), "NOUVELLE", LocalDate.parse("2026-11-20"), Optional.empty());
        UUID categories = catalogues.catalogue("categorie");
        UUID agents = catalogues.catalogue("agent");
        UUID mesures = catalogues.catalogue("mesure");
        catalogues.correspondance(categories, SPI, "COURTE", courteDuree);
        catalogues.correspondance(agents, SPI, "NORO", norovirus);
        catalogues.correspondance(mesures, SPI, "ISOL", isolement);
        catalogues.correspondance(mesures, SPI, "COH", cohorte);
        memoire.enregistrer(new ParametresEclosion(locataire, new ParametresEclosion.Designation(Optional.of(new CatalogueRef(categories)),
                Optional.of(new CatalogueRef(agents)), Optional.of(new CatalogueRef(mesures)), Optional.empty()),
                ParametresEclosion.initiaux(locataire).regles()));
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

    private static EclosionReprisVue vue(EclosionReprisVue.Source source, LocalDate debut, Optional<LocalDate> cloture) {
        return new EclosionReprisVue("SPI-2026-01", source, new EclosionReprisVue.Periode(debut, cloture), "pilote-1");
    }

    private static EclosionReprisVue.Source source(List<String> installations, Optional<String> agent, List<String> mesures) {
        return new EclosionReprisVue.Source(SPI, installations, "COURTE", agent, mesures);
    }

    private IssueRepriseEclosionVue reprendre(EclosionReprisVue vue) {
        return reprise.traiter(new ReprendreEclosionCommande(locataire, vue));
    }

    private List<ErreurChamp> erreurs(EclosionReprisVue vue) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprendre(vue)).actual().erreurs();
    }

    @Test
    void doitReprendreUneEclosionClotureeTraduiteEtSigneeDuPilote() {
        // Arrange
        EclosionReprisVue vue = vue(source(List.of("HULL", "GATINEAU"), Optional.of("NORO"), List.of("ISOL", "COH")), DEBUT,
                Optional.of(LocalDate.parse("2026-10-20")));
        Signature pilote = new Signature(new Acteur("pilote-1"), MAINTENANT);

        // Act
        IssueRepriseEclosionVue issue = reprendre(vue);

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(memoire.eclosions()).singleElement().satisfies(eclosion -> {
            assertThat(eclosion.ouverture()).isEqualTo(new Eclosion.Ouverture(eclosion.ouverture().numero(), new ValeurRef(courteDuree),
                    Optional.of(new ValeurRef(norovirus)), DEBUT, pilote, Optional.of(new SystemeSource(SPI))));
            assertThat(eclosion.ouverture().numero().valeur()).isEqualTo("SPI-2026-01");
            assertThat(eclosion.perimetre()).isEqualTo(new Eclosion.Perimetre(Set.of(new InstallationRef(hull),
                    new InstallationRef(gatineau)), Set.of(new ValeurRef(isolement), new ValeurRef(cohorte))));
            assertThat(eclosion.suivi()).isEqualTo(new Eclosion.Suivi(List.of(),
                    Optional.of(new Cloture(LocalDate.parse("2026-10-20"), pilote)), 0));
        });
    }

    @Test
    void doitReprendreUneEclosionOuverteSansAgentNiMesure() {
        // Act
        IssueRepriseEclosionVue issue = reprendre(vue(source(List.of("HULL"), Optional.empty(), List.of()), DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(memoire.eclosions()).singleElement().satisfies(eclosion -> {
            assertThat(eclosion.estOuverte()).isTrue();
            assertThat(eclosion.ouverture().agent()).isEmpty();
            assertThat(eclosion.perimetre().mesures()).isEmpty();
        });
    }

    static Stream<Arguments> lignesFautives() {
        List<String> hull = List.of("HULL");
        return Stream.of(
                Arguments.of(vue(source(List.of(), Optional.empty(), List.of()), DEBUT, Optional.empty()),
                        new ErreurChamp("lieux", "eclosion.lieux-requis")),
                Arguments.of(vue(source(List.of("HULL", "INCONNUE"), Optional.empty(), List.of()), DEBUT, Optional.empty()),
                        new ErreurChamp("lieux", "eclosion.reprise.installation-inconnue")),
                Arguments.of(vue(source(List.of("GATINEAU"), Optional.empty(), List.of()), LocalDate.parse("2026-10-15"), Optional.empty()),
                        new ErreurChamp("lieux", "eclosion.reprise.installation-fermee")),
                Arguments.of(vue(source(List.of("NOUVELLE"), Optional.empty(), List.of()), DEBUT, Optional.of(LocalDate.parse("2026-11-19"))),
                        new ErreurChamp("lieux", "eclosion.reprise.installation-fermee")),
                Arguments.of(vue(new EclosionReprisVue.Source(SPI, hull, "INCONNUE", Optional.empty(), List.of()), DEBUT, Optional.empty()),
                        new ErreurChamp("categorieId", "eclosion.reprise.categorie-sans-correspondance")),
                Arguments.of(vue(source(hull, Optional.of("INCONNU"), List.of()), DEBUT, Optional.empty()),
                        new ErreurChamp("agentId", "eclosion.reprise.agent-sans-correspondance")),
                Arguments.of(vue(source(hull, Optional.empty(), List.of("ISOL", "INCONNUE")), DEBUT, Optional.empty()),
                        new ErreurChamp("mesures", "eclosion.reprise.mesure-sans-correspondance")),
                Arguments.of(vue(source(hull, Optional.empty(), List.of()), AUJOURDHUI.plusDays(1), Optional.empty()),
                        new ErreurChamp("debut", "eclosion.reprise.debut-futur")),
                Arguments.of(vue(source(hull, Optional.empty(), List.of()), DEBUT, Optional.of(AUJOURDHUI.plusDays(1))),
                        new ErreurChamp("fin", "eclosion.reprise.fin-future")),
                Arguments.of(new EclosionReprisVue("SPI 01", source(hull, Optional.empty(), List.of()),
                        new EclosionReprisVue.Periode(DEBUT, Optional.empty()), "pilote-1"),
                        new ErreurChamp("numero", "eclosion.numero-invalide")),
                Arguments.of(vue(new EclosionReprisVue.Source(" ", hull, "COURTE", Optional.empty(), List.of()), DEBUT, Optional.empty()),
                        new ErreurChamp("systemeSource", "eclosion.reprise.systeme-source-invalide")));
    }

    /** R-4 à R-6 : chaque défaut d'une ligne rejette l'éclosion avec un code stable, sans rien créer. */
    @ParameterizedTest
    @MethodSource("lignesFautives")
    void doitRefuserUneEclosionPourChaqueDefaut(EclosionReprisVue vue, ErreurChamp attendue) {
        // Act
        List<ErreurChamp> refus = erreurs(vue);

        // Assert
        assertThat(refus).contains(attendue);
        assertThat(memoire.eclosions()).isEmpty();
    }

    @Test
    void doitRendreEnsembleLesErreursDeLaLigne() {
        // Arrange
        EclosionReprisVue vue = vue(new EclosionReprisVue.Source(SPI, List.of("INCONNUE"), "INCONNUE", Optional.of("INCONNU"),
                List.of("INCONNUE")), AUJOURDHUI.plusDays(1), Optional.empty());

        // Act
        List<ErreurChamp> refus = erreurs(vue);

        // Assert
        assertThat(refus).extracting(ErreurChamp::code).containsExactly("eclosion.reprise.installation-inconnue",
                "eclosion.reprise.categorie-sans-correspondance", "eclosion.reprise.agent-sans-correspondance",
                "eclosion.reprise.mesure-sans-correspondance", "eclosion.reprise.debut-futur");
    }

    @Test
    void doitNeRienResoudreSansCatalogueDesigne() {
        // Arrange
        memoire.enregistrer(ParametresEclosion.initiaux(locataire));

        // Act
        List<ErreurChamp> refus = erreurs(vue(source(List.of("HULL"), Optional.empty(), List.of()), DEBUT, Optional.empty()));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("categorieId", "eclosion.reprise.categorie-sans-correspondance"));
    }

    /** R-7 : le doublon se reconnaît avant toute traduction ; la relance reste sans risque même si une correspondance a disparu. */
    @Test
    void doitReconnaitreLeDoublonMemeSansCorrespondanceALaRelance() {
        // Arrange
        EclosionReprisVue vue = vue(source(List.of("HULL"), Optional.empty(), List.of()), DEBUT, Optional.empty());
        reprendre(vue);
        memoire.enregistrer(ParametresEclosion.initiaux(locataire));

        // Act
        IssueRepriseEclosionVue issue = reprendre(vue);

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.DOUBLON);
        assertThat(memoire.eclosions()).hasSize(1);
    }

    @Test
    void doitAdmettreUneInstallationOuverteLeJourMemeDeLaCloture() {
        // Act
        IssueRepriseEclosionVue issue = reprendre(vue(source(List.of("NOUVELLE"), Optional.empty(), List.of()), DEBUT,
                Optional.of(LocalDate.parse("2026-11-20"))));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
    }

    @Test
    void doitAdmettreUneInstallationOuverteJusquAuDebut() {
        // Act
        IssueRepriseEclosionVue issue = reprendre(vue(source(List.of("GATINEAU"), Optional.empty(), List.of()),
                LocalDate.parse("2026-10-14"), Optional.of(LocalDate.parse("2026-10-30"))));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
    }
}
