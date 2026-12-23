package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionsFixes;
import ca.vinaitsolution.pci.surveillance.application.commande.CreerDefinitionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerParametresSurveillanceCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.PublierVersionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.RedigerVersionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CreerDefinitionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerParametresSurveillanceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FabriqueCriteresGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.PublierVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.RedigerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireParametresSurveillanceRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireParametresSurveillanceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.ParametresSurveillanceVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.AutoApprobation;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Création, rédaction et publication des définitions avec des doublures (ST-03, règles 2, 5 à 7 ; CA-1, CA-4). */
class CommandesDefinitionTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-15");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes voisins = new VoisinsSurveillanceFixes();
    private final ExpositionsFixes expositions = new ExpositionsFixes();
    private final UUID creee = UUID.randomUUID();
    private final UUID programme = UUID.randomUUID();
    private final UUID programmeRetire = UUID.randomUUID();
    private final UUID sarm = UUID.randomUUID();
    private final UUID hemoculture = UUID.randomUUID();
    private final RedigerVersionGestionnaire redaction = new RedigerVersionGestionnaire(memoire,
            new FabriqueCriteresGestionnaire(voisins, voisins, expositions));
    private final PublierVersionGestionnaire publication = new PublierVersionGestionnaire(memoire, horloge());
    private UUID programmes;

    @BeforeEach
    void configurer() {
        programmes = voisins.catalogue("programme");
        voisins.valeur(programmes, programme, true);
        voisins.valeur(programmes, programmeRetire, false);
        UUID organismes = voisins.catalogue("organisme");
        UUID specimens = voisins.catalogue("type-specimen");
        voisins.valeur(organismes, sarm, true);
        voisins.valeur(specimens, hemoculture, true);
        voisins.laboratoire(organismes, specimens);
        memoire.enregistrer(new ParametresSurveillance(locataire, Optional.of(new CatalogueRef(programmes)), WorkflowCas.vide()));
    }

    @Test
    void doitCreerUneDefinitionDuProgrammeDesigne() {
        // Act
        DefinitionId id = creer("sarm-nosocomial", Optional.of(programme));

        // Assert
        assertThat(id.valeur()).isEqualTo(creee);
        assertThat(memoire.charger(locataire, id)).get().satisfies(definition -> {
            assertThat(definition.identite().programme()).isEqualTo(new ValeurRef(programme));
            assertThat(definition.versions()).isEmpty();
        });
    }

    @Test
    void doitRefuserUnProgrammeAbsentRetireOuSansCatalogueDesigne() {
        // Arrange
        memoire.enregistrer(ParametresSurveillance.initiaux(locataire));
        CreerDefinitionCommande commande = new CreerDefinitionCommande(locataire, "sarm", Map.of("fr-CA", "SARM"),
                Optional.of(programme));
        CreerDefinitionGestionnaire creation = new CreerDefinitionGestionnaire(memoire, memoire, voisins, () -> creee);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> creation.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("programmeId", "surveillance.definition.programme-inconnu"));
    }

    @Test
    void doitRefuserUnProgrammeRetire() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> creer("sarm", Optional.of(programmeRetire)));
    }

    @Test
    void doitRefuserUnProgrammeAbsent() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> creer("sarm", Optional.empty()));
    }

    @Test
    void doitRedigerUnBrouillonAvecLesValeursDuLaboratoire() {
        // Arrange
        DefinitionId id = creer("sarm", Optional.of(programme));

        // Act
        int numero = redaction.traiter(rediger(id, List.of(new CritereSaisiVue("ORGANISME", List.of(sarm), Optional.empty()),
                new CritereSaisiVue("SPECIMEN", List.of(hemoculture), Optional.empty()),
                new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48)))));

        // Assert
        assertThat(numero).isEqualTo(1);
        assertThat(memoire.charger(locataire, id).orElseThrow().brouillon().orElseThrow().criteres().liste()).containsExactly(
                new Critere.Organisme(Set.of(new ValeurRef(sarm))), new Critere.Specimen(Set.of(new ValeurRef(hemoculture))),
                new Critere.DelaiAdmission(48));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("criteresRefuses")
    void doitRefuserUnCritereNonConforme(String cas, CritereSaisiVue critere, String code) {
        // Arrange
        DefinitionId id = creer("sarm", Optional.of(programme));
        RedigerVersionCommande commande = rediger(id, List.of(critere));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> redaction.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("criteres", code));
    }

    static Stream<Arguments> criteresRefuses() {
        return Stream.of(
                Arguments.of("type inconnu (CA-4)", new CritereSaisiVue("EXPRESSION", List.of(), Optional.empty()),
                        "surveillance.critere.type-inconnu"),
                Arguments.of("organisme hors catalogue", new CritereSaisiVue("ORGANISME", List.of(UUID.randomUUID()),
                        Optional.empty()), Critere.VALEURS_INVALIDES),
                Arguments.of("délai sans seuil", new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.empty()),
                        Critere.DELAI_INVALIDE),
                Arguments.of("exposition sans délai", new CritereSaisiVue("EXPOSITION", List.of(), Optional.empty(), Optional.of(48)),
                        Critere.DELAI_INVALIDE),
                Arguments.of("exposition sans délai de retrait", new CritereSaisiVue("EXPOSITION", List.of(), Optional.of(24),
                        Optional.empty()), Critere.DELAI_INVALIDE));
    }

    @Test
    void doitRefuserDesSpecimensQuandLeLaboratoireNEnDesigneAucun() {
        // Arrange
        VoisinsSurveillanceFixes sansLaboratoire = new VoisinsSurveillanceFixes();
        RedigerVersionGestionnaire redactionSansLaboratoire = new RedigerVersionGestionnaire(memoire,
                new FabriqueCriteresGestionnaire(sansLaboratoire, sansLaboratoire, expositions));
        RedigerVersionCommande commande = rediger(creer("sarm", Optional.of(programme)),
                List.of(new CritereSaisiVue("SPECIMEN", List.of(hemoculture), Optional.empty())));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> redactionSansLaboratoire.traiter(commande));
    }

    @Test
    void doitRefuserDeRedigerUneDefinitionInconnue() {
        // Arrange
        RedigerVersionCommande commande = rediger(new DefinitionId(UUID.randomUUID()),
                List.of(new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48))));

        // Act & Assert
        assertThatExceptionOfType(DefinitionIntrouvable.class).isThrownBy(() -> redaction.traiter(commande));
    }

    @Test
    void doitPublierAujourdhuiParDefautParUneAutrePersonne() {
        // Arrange
        DefinitionId id = creer("sarm", Optional.of(programme));
        redaction.traiter(rediger(id, List.of(new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48)))));

        // Act
        Version publiee = publication.traiter(new PublierVersionCommande(locataire, id.valeur(), Optional.empty(),
                SurveillanceFabrique.APPROBATRICE));

        // Assert
        assertThat(publiee.publication()).contains(new Version.Publication(AUJOURDHUI, SurveillanceFabrique.APPROBATRICE));
        assertThat(memoire.charger(locataire, id).orElseThrow().brouillon()).isEmpty();
    }

    @Test
    void doitRefuserQueLAuteurePublieSonPropreBrouillon() {
        // Arrange
        DefinitionId id = creer("sarm", Optional.of(programme));
        redaction.traiter(rediger(id, List.of(new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48)))));
        PublierVersionCommande commande = new PublierVersionCommande(locataire, id.valeur(), Optional.of(AUJOURDHUI),
                SurveillanceFabrique.AUTEURE);

        // Act & Assert
        assertThatExceptionOfType(AutoApprobation.class).isThrownBy(() -> publication.traiter(commande));
    }

    @Test
    void doitRefuserDePublierUneDefinitionInconnue() {
        // Arrange
        PublierVersionCommande commande = new PublierVersionCommande(locataire, UUID.randomUUID(), Optional.empty(),
                SurveillanceFabrique.APPROBATRICE);

        // Act & Assert
        assertThatExceptionOfType(DefinitionIntrouvable.class).isThrownBy(() -> publication.traiter(commande));
    }

    @Test
    void doitDesignerPuisLireLeCatalogueDesProgrammesEtLesValeursProposees() {
        // Arrange
        new DesignerParametresSurveillanceGestionnaire(memoire, voisins)
                .traiter(new DesignerParametresSurveillanceCommande(locataire, Optional.of(programmes)));
        LireParametresSurveillanceGestionnaire lecture = new LireParametresSurveillanceGestionnaire(memoire, voisins, voisins, expositions);

        // Act
        ParametresSurveillanceVue vue = lecture.traiter(new LireParametresSurveillanceRequete(locataire));

        // Assert
        assertThat(vue.catalogueProgrammesId()).contains(programmes);
        assertThat(vue.valeurs().programmes()).extracting(valeur -> valeur.id()).containsExactly(programme, programmeRetire);
        assertThat(vue.valeurs().laboratoire().organismes()).extracting(valeur -> valeur.id()).containsExactly(sarm);
        assertThat(vue.valeurs().laboratoire().specimens()).extracting(valeur -> valeur.id()).containsExactly(hemoculture);
        assertThat(vue.catalogues()).hasSize(3);
    }

    @Test
    void doitNeProposerAucuneValeurSansDesignation() {
        // Arrange
        VoisinsSurveillanceFixes sansLaboratoire = new VoisinsSurveillanceFixes();
        LireParametresSurveillanceGestionnaire lecture = new LireParametresSurveillanceGestionnaire(new SurveillanceMemoire(),
                sansLaboratoire, sansLaboratoire, expositions);

        // Act
        ParametresSurveillanceVue vue = lecture.traiter(new LireParametresSurveillanceRequete(locataire));

        // Assert
        assertThat(vue.catalogueProgrammesId()).isEmpty();
        assertThat(vue.valeurs()).isEqualTo(new ParametresSurveillanceVue.Valeurs(List.of(),
                new ParametresSurveillanceVue.Laboratoire(List.of(), List.of()), new ParametresSurveillanceVue.Workflow(List.of(), List.of())));
    }

    @Test
    void doitRefuserLeCatalogueDUnAutreTenant() {
        // Arrange
        DesignerParametresSurveillanceGestionnaire designation = new DesignerParametresSurveillanceGestionnaire(memoire, voisins);
        DesignerParametresSurveillanceCommande commande = new DesignerParametresSurveillanceCommande(locataire,
                Optional.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("catalogueProgrammesId", "surveillance.parametres.catalogue-inconnu"));
    }

    private DefinitionId creer(String code, Optional<UUID> programmeChoisi) {
        return new CreerDefinitionGestionnaire(memoire, memoire, voisins, () -> creee)
                .traiter(new CreerDefinitionCommande(locataire, code, Map.of("fr-CA", "SARM nosocomial"), programmeChoisi));
    }

    private RedigerVersionCommande rediger(DefinitionId id, List<CritereSaisiVue> criteres) {
        return new RedigerVersionCommande(locataire, id.valeur(), criteres, SurveillanceFabrique.AUTEURE);
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-03-15T13:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return AUJOURDHUI;
            }
        };
    }
}
