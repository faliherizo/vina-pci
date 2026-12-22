package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionsFixes;
import ca.vinaitsolution.pci.surveillance.application.commande.ImporterJeuReferenceCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ComparaisonJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CreerDefinitionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.FabriqueCriteresGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ImporterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.RedigerVersionGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.TraductionJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.ConsulterJeuReferenceRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ConsulterJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.application.vue.EtatJeuReferenceVue;
import ca.vinaitsolution.pci.surveillance.application.vue.EtatJeuReferenceVue.Etat;
import ca.vinaitsolution.pci.surveillance.application.vue.JeuReferenceVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.JeuReferenceAbsent;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Jeu de définitions de référence (ST-31, R-2 à R-4) : traduction des codes, état de chaque définition, import en brouillons. */
class JeuReferenceApplicationTest {

    private static final JeuReferenceVue.Definition SARM = new JeuReferenceVue.Definition("bacteriemie-sarm",
            Map.of("fr-CA", "Bactériémie à SARM"), "BACT", List.of(
                    new JeuReferenceVue.Critere("ORGANISME", List.of("SARM"), Optional.empty(), Optional.empty()),
                    new JeuReferenceVue.Critere("SPECIMEN", List.of("HEMO"), Optional.empty(), Optional.empty()),
                    new JeuReferenceVue.Critere("DELAI_ADMISSION", List.of(), Optional.of(48), Optional.empty())));
    private static final JeuReferenceVue.Definition ERV = new JeuReferenceVue.Definition("colonisation-erv",
            Map.of("fr-CA", "Colonisation à ERV"), "BMR", List.of(
                    new JeuReferenceVue.Critere("ORGANISME", List.of("ERV", "ERV-B"), Optional.empty(), Optional.empty())));
    private static final JeuReferenceVue.Definition INCONNU = new JeuReferenceVue.Definition("type-inconnu",
            Map.of("fr-CA", "Type inconnu"), "BACT", List.of(
                    new JeuReferenceVue.Critere("ODEUR", List.of(), Optional.empty(), Optional.empty())));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes voisins = new VoisinsSurveillanceFixes();
    private final ExpositionsFixes expositions = new ExpositionsFixes();
    private final List<DefinitionVue> existantes = new ArrayList<>();
    private final UUID bacteriemies = UUID.randomUUID();
    private final UUID sarm = UUID.randomUUID();
    private final UUID hemoculture = UUID.randomUUID();
    private final UUID creee = UUID.randomUUID();
    private Optional<JeuReferenceVue> jeu = Optional.of(new JeuReferenceVue("r1", List.of(SARM, ERV)));

    @BeforeEach
    void configurer() {
        UUID programmes = voisins.catalogue("programme");
        voisins.valeur(programmes, bacteriemies, "BACT", true);
        voisins.valeur(programmes, UUID.randomUUID(), "BMR", true);
        UUID organismes = voisins.catalogue("organisme");
        UUID specimens = voisins.catalogue("type-specimen");
        voisins.valeur(organismes, sarm, "SARM", true);
        voisins.valeur(organismes, UUID.randomUUID(), "ERV", true);
        voisins.valeur(organismes, UUID.randomUUID(), "ERV-B", false);
        voisins.valeur(specimens, hemoculture, "HEMO", true);
        voisins.laboratoire(organismes, specimens);
        memoire.enregistrer(new ParametresSurveillance(locataire, Optional.of(new CatalogueRef(programmes)), WorkflowCas.vide()));
    }

    @Test
    void doitTraduireLesCodesDansLesCataloguesDesignes() {
        // Arrange
        TraductionJeuReferenceGestionnaire.CataloguesTenant catalogues = traduction().charger(locataire);

        // Act
        TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite = catalogues.traduire(SARM);

        // Assert
        assertThat(traduite.estComplete()).isTrue();
        assertThat(traduite.programme()).contains(bacteriemies);
        assertThat(traduite.criteres()).containsExactly(new CritereSaisiVue("ORGANISME", List.of(sarm), Optional.empty()),
                new CritereSaisiVue("SPECIMEN", List.of(hemoculture), Optional.empty()),
                new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48)));
    }

    @Test
    void doitListerUnCodeRetireCommeManquant() {
        // Arrange
        TraductionJeuReferenceGestionnaire.CataloguesTenant catalogues = traduction().charger(locataire);

        // Act
        TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite = catalogues.traduire(ERV);

        // Assert
        assertThat(traduite.estComplete()).isFalse();
        assertThat(traduite.manquants()).containsExactly("ORGANISME:ERV-B");
    }

    @Test
    void doitListerUnTypeInconnuEtUnProgrammeAbsent() {
        // Arrange
        TraductionJeuReferenceGestionnaire.CataloguesTenant catalogues = traduction().charger(locataire);
        JeuReferenceVue.Definition sansProgramme = new JeuReferenceVue.Definition("x", Map.of("fr-CA", "X"), "AUTRE",
                INCONNU.criteres());

        // Act
        TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite = catalogues.traduire(sansProgramme);

        // Assert
        assertThat(traduite.manquants()).containsExactly("programme:AUTRE", "type:ODEUR");
    }

    @Test
    void doitTenirToutCodeIntrouvableSansCataloguesDesignes() {
        // Arrange
        VoisinsSurveillanceFixes sansDesignation = new VoisinsSurveillanceFixes();
        TraductionJeuReferenceGestionnaire.CataloguesTenant catalogues = new TraductionJeuReferenceGestionnaire(sansDesignation,
                sansDesignation, new ExpositionsFixes(), new SurveillanceMemoire()).charger(locataire);

        // Act
        TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite = catalogues.traduire(SARM);

        // Assert
        assertThat(traduite.manquants()).containsExactly("programme:BACT", "ORGANISME:SARM", "SPECIMEN:HEMO");
    }

    @Test
    void doitDonnerLEtatDeChaqueDefinitionDuJeu() {
        // Arrange
        ConsulterJeuReferenceGestionnaire consultation = new ConsulterJeuReferenceGestionnaire(comparaison());

        // Act
        Optional<EtatJeuReferenceVue> etat = consultation.traiter(new ConsulterJeuReferenceRequete(locataire));

        // Assert
        assertThat(etat).get().satisfies(vue -> {
            assertThat(vue.revision()).isEqualTo("r1");
            assertThat(vue.definitions()).extracting(EtatJeuReferenceVue.Definition::etat).containsExactly(Etat.NOUVELLE, Etat.A_COMPLETER);
            assertThat(vue.definitions().get(1).manquants()).containsExactly("ORGANISME:ERV-B");
        });
    }

    @Test
    void doitNeRienComparerSansJeu() {
        // Arrange
        jeu = Optional.empty();

        // Act
        Optional<EtatJeuReferenceVue> etat = new ConsulterJeuReferenceGestionnaire(comparaison())
                .traiter(new ConsulterJeuReferenceRequete(locataire));

        // Assert
        assertThat(etat).isEmpty();
    }

    @Test
    void doitTenirAJourUneDefinitionAuxMemesCriteresDansUnAutreOrdre() {
        // Arrange
        existantes.add(existante(SARM.code(), version(List.of(critereDelai(), critereSpecimen(), critereSarm()), "pilote", true)));

        // Act
        Etat etat = etatDe(SARM.code());

        // Assert
        assertThat(etat).isEqualTo(Etat.A_JOUR);
    }

    @Test
    void doitTenirAJourUnBrouillonIdentiqueDeLEditeur() {
        // Arrange
        existantes.add(existante(SARM.code(), version(List.of(critereSarm(), critereSpecimen(), critereDelai()),
                ComparaisonJeuReferenceGestionnaire.AUTEUR_EDITEUR + "r0", false)));

        // Act
        Etat etat = etatDe(SARM.code());

        // Assert
        assertThat(etat).isEqualTo(Etat.A_JOUR);
    }

    @Test
    void doitComparerLaDerniereVersionDUneDefinitionQuiEnCompteDeux() {
        // Arrange
        existantes.add(new DefinitionVue(UUID.randomUUID(), SARM.code(), Map.of("fr-CA", SARM.code()), bacteriemies, List.of(
                version(List.of(critereSarm()), "pilote", true),
                version(List.of(critereSarm(), critereSpecimen(), critereDelai()), "pilote", true))));

        // Act
        Etat etat = etatDe(SARM.code());

        // Assert
        assertThat(etat).isEqualTo(Etat.A_JOUR);
    }

    @Test
    void doitSignalerUneDefinitionModifiee() {
        // Arrange
        existantes.add(existante(SARM.code(), version(List.of(critereSarm()), "pilote", true)));

        // Act
        Etat etat = etatDe(SARM.code());

        // Assert
        assertThat(etat).isEqualTo(Etat.MODIFIEE);
    }

    @Test
    void doitPreserverLeBrouillonDUnePersonne() {
        // Arrange
        existantes.add(existante(SARM.code(), version(List.of(critereSarm()), "pilote", false)));

        // Act
        Etat etat = etatDe(SARM.code());

        // Assert
        assertThat(etat).isEqualTo(Etat.BROUILLON_EN_COURS);
    }

    @Test
    void doitImporterLesDefinitionsNouvellesEnBrouillonsDeLEditeur() {
        // Arrange
        ImporterJeuReferenceGestionnaire importation = importation();

        // Act
        int brouillons = importation.traiter(new ImporterJeuReferenceCommande(locataire));

        // Assert
        assertThat(brouillons).isEqualTo(1);
        assertThat(memoire.charger(locataire, new DefinitionId(creee))).get().satisfies(definition -> {
            assertThat(definition.identite().code().valeur()).isEqualTo(SARM.code());
            assertThat(definition.brouillon()).get().satisfies(brouillon -> assertThat(brouillon.auteur().sujet())
                    .isEqualTo("editeur:inspq:r1"));
        });
    }

    @Test
    void doitRedigerUnBrouillonSurLaDefinitionModifieeExistante() {
        // Arrange
        memoire.ajouter(Definition.creer(new DefinitionId(creee), locataire, new Definition.Identite(
                new ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition(SARM.code()),
                new ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles(SARM.libelles()),
                new ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef(bacteriemies))));
        existantes.add(new DefinitionVue(creee, SARM.code(), SARM.libelles(), bacteriemies,
                List.of(version(List.of(critereSarm()), "pilote", true))));

        // Act
        int brouillons = importation().traiter(new ImporterJeuReferenceCommande(locataire));

        // Assert
        assertThat(brouillons).isEqualTo(1);
        assertThat(memoire.charger(locataire, new DefinitionId(creee)).orElseThrow().brouillon()).isPresent();
    }

    @Test
    void doitRefuserLImportSansJeu() {
        // Arrange
        jeu = Optional.empty();
        ImporterJeuReferenceGestionnaire importation = importation();

        // Act & Assert
        assertThatThrownBy(() -> importation.traiter(new ImporterJeuReferenceCommande(locataire))).isInstanceOf(JeuReferenceAbsent.class);
    }

    @ParameterizedTest
    @EnumSource(Etat.class)
    void doitNImporterQueLesDefinitionsNouvellesOuModifiees(Etat etat) {
        // Act
        boolean estImportable = etat.estImportable();

        // Assert
        assertThat(estImportable).isEqualTo(etat == Etat.NOUVELLE || etat == Etat.MODIFIEE);
    }

    private TraductionJeuReferenceGestionnaire traduction() {
        return new TraductionJeuReferenceGestionnaire(voisins, voisins, expositions, memoire);
    }

    private ComparaisonJeuReferenceGestionnaire comparaison() {
        return new ComparaisonJeuReferenceGestionnaire(() -> jeu, traduction(), new LectureFixe());
    }

    private ImporterJeuReferenceGestionnaire importation() {
        return new ImporterJeuReferenceGestionnaire(comparaison(), new CreerDefinitionGestionnaire(memoire, memoire, voisins,
                () -> creee), new RedigerVersionGestionnaire(memoire, new FabriqueCriteresGestionnaire(voisins, voisins, expositions)));
    }

    private Etat etatDe(String code) {
        return comparaison().comparer(locataire).orElseThrow().definitions().stream()
                .filter(definition -> definition.traduite().source().code().equals(code)).findFirst().orElseThrow().etat();
    }

    private DefinitionVue existante(String code, DefinitionVue.VersionVue version) {
        return new DefinitionVue(UUID.randomUUID(), code, Map.of("fr-CA", code), bacteriemies, List.of(version));
    }

    private static DefinitionVue.VersionVue version(List<CritereSaisiVue> criteres, String auteur, boolean estPubliee) {
        return new DefinitionVue.VersionVue(1, criteres, auteur, estPubliee ? Optional.of(LocalDate.parse("2026-01-01")) : Optional.empty(),
                estPubliee ? Optional.of("approbateur") : Optional.empty());
    }

    private CritereSaisiVue critereSarm() {
        return new CritereSaisiVue("ORGANISME", List.of(sarm), Optional.empty());
    }

    private CritereSaisiVue critereSpecimen() {
        return new CritereSaisiVue("SPECIMEN", List.of(hemoculture), Optional.empty());
    }

    private static CritereSaisiVue critereDelai() {
        return new CritereSaisiVue("DELAI_ADMISSION", List.of(), Optional.of(48));
    }

    /** Définitions existantes fixées par le test. */
    private final class LectureFixe implements SurveillanceLecture {
        @Override
        public List<DefinitionVue> definitions(LocataireId locataireLu) {
            return List.copyOf(existantes);
        }

        @Override
        public Page<CasVue> cas(LocataireId locataireLu, FiltreCas filtre, Pagination pagination) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<CasDetailVue> cas(LocataireId locataireLu, CasId cas) {
            throw new UnsupportedOperationException();
        }
    }
}
