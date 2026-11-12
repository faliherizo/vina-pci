package ca.vinaitsolution.pci.surveillance.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.AucunBrouillon;
import ca.vinaitsolution.pci.surveillance.domaine.exception.AutoApprobation;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EffetAnterieur;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.EvaluationId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.tuple;

/** Cycle des versions d'une définition (ST-03, règles 2, 5, 7, 8 ; CA-1, CA-2). */
class DefinitionDomaineTest {

    private static final LocalDate PREMIER_JANVIER = LocalDate.parse("2026-01-01");
    private static final LocalDate PREMIER_MARS = LocalDate.parse("2026-03-01");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final Definition definition = SurveillanceFabrique.definition(locataire, "sarm-nosocomial");

    @Test
    void doitOuvrirUnPremierBrouillon() {
        // Act
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Assert
        assertThat(definition.brouillon()).get().satisfies(brouillon -> {
            assertThat(brouillon.numero()).isEqualTo(1);
            assertThat(brouillon.estPubliee()).isFalse();
            assertThat(brouillon.auteur()).isEqualTo(SurveillanceFabrique.AUTEURE);
        });
    }

    @Test
    void doitRemplacerLeBrouillonExistant() {
        // Arrange
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Act
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.APPROBATRICE);

        // Assert
        assertThat(definition.versions()).singleElement().extracting(Version::auteur).isEqualTo(SurveillanceFabrique.APPROBATRICE);
    }

    @Test
    void doitOuvrirLaVersionSuivanteApresUnePublication() {
        // Arrange
        Definition publiee = SurveillanceFabrique.publiee(locataire, "sarm", PREMIER_JANVIER);

        // Act
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Assert
        assertThat(publiee.versions()).extracting(Version::numero, Version::estPubliee)
                .containsExactly(tuple(1, true), tuple(2, false));
    }

    @Test
    void doitPublierLeBrouillonParUneAutrePersonne() {
        // Arrange
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Act
        Version publiee = definition.publier(PREMIER_JANVIER, SurveillanceFabrique.APPROBATRICE);

        // Assert
        assertThat(publiee.publication()).contains(new Version.Publication(PREMIER_JANVIER, SurveillanceFabrique.APPROBATRICE));
        assertThat(definition.brouillon()).isEmpty();
    }

    @Test
    void doitRefuserLAutoApprobation() {
        // Arrange
        definition.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Act & Assert
        assertThatExceptionOfType(AutoApprobation.class)
                .isThrownBy(() -> definition.publier(PREMIER_JANVIER, SurveillanceFabrique.AUTEURE))
                .extracting(AutoApprobation::code).isEqualTo("surveillance.definition.auto-approbation");
    }

    @Test
    void doitRefuserDePublierSansBrouillon() {
        // Act & Assert
        assertThatExceptionOfType(AucunBrouillon.class)
                .isThrownBy(() -> definition.publier(PREMIER_JANVIER, SurveillanceFabrique.APPROBATRICE));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025-12-31", "2026-01-01"})
    void doitExigerUneDateDEffetPosterieureALaDernierePublication(String effet) {
        // Arrange
        Definition publiee = SurveillanceFabrique.publiee(locataire, "sarm", PREMIER_JANVIER);
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        LocalDate effetDu = LocalDate.parse(effet);

        // Act & Assert
        assertThatExceptionOfType(EffetAnterieur.class)
                .isThrownBy(() -> publiee.publier(effetDu, SurveillanceFabrique.APPROBATRICE));
    }

    @ParameterizedTest(name = "prélevé le {0} → version {1}")
    @CsvSource({"2026-02-28, 1", "2026-03-01, 2", "2026-06-30, 2"})
    void doitAppliquerLaVersionEnVigueurALaDateDuPrelevement(String jour, int numero) {
        // Arrange
        Definition publiee = SurveillanceFabrique.publiee(locataire, "sarm", PREMIER_JANVIER);
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);
        publiee.publier(PREMIER_MARS, SurveillanceFabrique.APPROBATRICE);

        // Act
        Optional<Version> applicable = publiee.versionApplicable(LocalDate.parse(jour));

        // Assert
        assertThat(applicable).get().extracting(Version::numero).isEqualTo(numero);
    }

    @Test
    void doitNAppliquerAucuneVersionAvantLaPremiereDateDEffetNiUnBrouillon() {
        // Arrange
        Definition publiee = SurveillanceFabrique.publiee(locataire, "sarm", PREMIER_MARS);
        publiee.rediger(SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE);

        // Act
        Optional<Version> applicable = publiee.versionApplicable(PREMIER_JANVIER);

        // Assert
        assertThat(applicable).isEmpty();
        assertThat(publiee.version(2)).get().extracting(Version::estPubliee).isEqualTo(false);
        assertThat(publiee.version(3)).isEmpty();
    }

    @Test
    void doitRefuserUnNumeroDeVersionNul() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Version(0, SurveillanceFabrique.sarmEnHemocultureApres48h(),
                SurveillanceFabrique.AUTEURE, Optional.empty()));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"SARM", "-sarm", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "sarm nosocomial"})
    void doitRefuserUnCodeInvalide(String code) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new CodeDefinition(code))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("code", "surveillance.definition.code-invalide"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("libellesInvalides")
    void doitRefuserDesLibellesInvalides(String cas, Map<String, String> libelles) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Libelles(libelles))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("libelles", "surveillance.definition.libelles-invalides"));
    }

    static Stream<Arguments> libellesInvalides() {
        return Stream.of(Arguments.of("sans français", Map.of("en-CA", "MRSA")), Arguments.of("blanc", Map.of("fr-CA", " ")),
                Arguments.of("trop long", Map.of("fr-CA", "S".repeat(121))));
    }

    @Test
    void doitAccepterDesLibellesDeLongueurMaximale() {
        // Act
        Libelles libelles = new Libelles(Map.of("fr-CA", "S".repeat(120), "en-CA", "MRSA"));

        // Assert
        assertThat(libelles.parLangue()).hasSize(2);
    }

    @Test
    void doitDesignerLeCatalogueDesProgrammes() {
        // Arrange
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(locataire);
        CatalogueRef programmes = new CatalogueRef(UUID.randomUUID());

        // Act
        parametres.designer(Optional.of(programmes));

        // Assert
        assertThat(parametres.programmes()).contains(programmes);
        assertThat(parametres.locataire()).isEqualTo(locataire);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("codes")
    void doitPorterUnCodeStable(ExceptionMetier exception, String code) {
        // Act
        String porte = exception.code();

        // Assert
        assertThat(porte).isEqualTo(code);
    }

    static Stream<Arguments> codes() {
        return Stream.of(Arguments.of(new DefinitionIntrouvable(), "surveillance.definition.introuvable"),
                Arguments.of(new CodeDefinitionDejaUtilise(), "surveillance.definition.code-deja-utilise"),
                Arguments.of(new AucunBrouillon(), "surveillance.definition.aucun-brouillon"),
                Arguments.of(new EffetAnterieur(), "surveillance.definition.effet-anterieur"));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"LIRE, surveillance.lire", "ADMINISTRER, surveillance.administrer", "APPROUVER, surveillance.approuver"})
    void doitPorterLeCodeDeChaquePermission(PermissionSurveillance permission, String code) {
        // Act
        String porte = permission.code();

        // Assert
        assertThat(porte).isEqualTo(code);
    }

    @ParameterizedTest(name = "{index}")
    @MethodSource("nullites")
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Definition definition = SurveillanceFabrique.definition(locataire, "sarm");
        Definition.Identite identite = definition.identite();
        Evaluation.Application application = new Evaluation.Application(definition.id(), 1, new ResultatRef(UUID.randomUUID()));
        CasCandidat.Sujet sujet = new CasCandidat.Sujet(new PatientRef(UUID.randomUUID()), Optional.empty());
        CasId cas = new CasId(UUID.randomUUID());
        Instant maintenant = Instant.parse("2026-11-02T13:00:00Z");
        return Stream.of(() -> new DefinitionId(null), () -> new CasId(null), () -> new EvaluationId(null),
                () -> new PatientRef(null), () -> new InstallationRef(null), () -> new CatalogueRef(null),
                () -> new ResultatRef(null),
                () -> new Definition.Identite(null, identite.libelles(), identite.programme()),
                () -> new Definition.Identite(identite.code(), null, identite.programme()),
                () -> new Definition.Identite(identite.code(), identite.libelles(), null),
                () -> new Definition(null, locataire, identite, List.of()),
                () -> new Definition(definition.id(), null, identite, List.of()),
                () -> new Definition(definition.id(), locataire, null, List.of()),
                () -> new Version.Publication(null, SurveillanceFabrique.APPROBATRICE),
                () -> new Version.Publication(LocalDate.parse("2026-01-01"), null),
                () -> new Version(1, null, SurveillanceFabrique.AUTEURE, Optional.empty()),
                () -> new Version(1, SurveillanceFabrique.sarmEnHemocultureApres48h(), null, Optional.empty()),
                () -> new Version(1, SurveillanceFabrique.sarmEnHemocultureApres48h(), SurveillanceFabrique.AUTEURE, null),
                () -> new Evaluation.Application(null, 1, application.resultat()),
                () -> new Evaluation.Application(definition.id(), 1, null),
                () -> new Evaluation(null, application, true, List.of(), maintenant),
                () -> new Evaluation(new EvaluationId(UUID.randomUUID()), null, true, List.of(), maintenant),
                () -> new Evaluation(new EvaluationId(UUID.randomUUID()), application, true, List.of(), null),
                () -> new CasCandidat.Sujet(null, Optional.empty()),
                () -> new CasCandidat.Sujet(sujet.patient(), null),
                () -> new CasCandidat(null, locataire, sujet, application, maintenant),
                () -> new CasCandidat(cas, null, sujet, application, maintenant),
                () -> new CasCandidat(cas, locataire, null, application, maintenant),
                () -> new CasCandidat(cas, locataire, sujet, null, maintenant),
                () -> new CasCandidat(cas, locataire, sujet, application, null),
                () -> new ParametresSurveillance(null, Optional.empty()),
                () -> new ParametresSurveillance(locataire, null),
                () -> ParametresSurveillance.initiaux(locataire).designer(null));
    }
}
