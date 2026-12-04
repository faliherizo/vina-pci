package ca.vinaitsolution.pci.patient.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionDejaDefaite;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionImpossible;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionIntrouvable;
import ca.vinaitsolution.pci.patient.domaine.service.ResolutionSurvivant;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.FusionRepositoryMemoire;
import ca.vinaitsolution.pci.patient.doublure.FusionsFabrique;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Fusion de dossiers (ST-38, ADR 0041) : invariants, défusion unique, survivant final. */
class FusionPatientsTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PatientId premier = FusionsFabrique.patient();
    private final PatientId second = FusionsFabrique.patient();
    private final PatientId troisieme = FusionsFabrique.patient();
    private final FusionRepositoryMemoire fusions = new FusionRepositoryMemoire();
    private final ResolutionSurvivant resolution = new ResolutionSurvivant(fusions);

    @Test
    void doitAppliquerUneFusionActive() {
        // Act
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);

        // Assert
        assertThat(fusion.estActive()).isTrue();
        assertThat(fusion.historique().defusion()).isEmpty();
        assertThat(fusion.historique().application().le()).isEqualTo(FusionsFabrique.APPLIQUEE_LE);
    }

    @Test
    void doitRefuserDeFusionnerUnDossierAvecLuiMeme() {
        // Act & Assert
        assertThatExceptionOfType(FusionImpossible.class).isThrownBy(() -> new FusionPatients.Parties(premier, premier))
                .extracting(FusionImpossible::code).isEqualTo("patient.fusion.meme-dossier");
    }

    @Test
    void doitDefaireUneFusionEnLaTracant() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);

        // Act
        fusion.defaire(FusionsFabrique.defusion());

        // Assert
        assertThat(fusion.estActive()).isFalse();
        assertThat(fusion.historique().defusion()).contains(FusionsFabrique.defusion());
    }

    @Test
    void doitRefuserDeDefaireDeuxFois() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, premier, second);
        fusion.defaire(FusionsFabrique.defusion());

        // Act & Assert
        assertThatExceptionOfType(FusionDejaDefaite.class).isThrownBy(() -> fusion.defaire(FusionsFabrique.defusion()))
                .extracting(FusionDejaDefaite::code).isEqualTo("patient.fusion.deja-defaite");
    }

    @Test
    void doitRendreLeDossierLuiMemeSansFusion() {
        // Act
        PatientId survivant = resolution.survivant(locataire, premier);

        // Assert
        assertThat(survivant).isEqualTo(premier);
    }

    @Test
    void doitSuivreLaChaineDesFusionsActivesJusquAuSurvivantFinal() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, second, premier));
        fusions.ajouter(FusionsFabrique.fusion(locataire, troisieme, second));

        // Act
        PatientId survivant = resolution.survivant(locataire, premier);

        // Assert
        assertThat(survivant).isEqualTo(troisieme);
    }

    @Test
    void doitIgnorerUneFusionDefaite() {
        // Arrange
        FusionPatients fusion = FusionsFabrique.fusion(locataire, second, premier);
        fusion.defaire(FusionsFabrique.defusion());
        fusions.ajouter(fusion);

        // Act
        PatientId survivant = resolution.survivant(locataire, premier);

        // Assert
        assertThat(survivant).isEqualTo(premier);
    }

    @Test
    void doitInterrompreUneChaineSansFinVenueDUneDonneeCorrompue() {
        // Arrange
        fusions.ajouter(FusionsFabrique.fusion(locataire, second, premier));
        fusions.ajouter(FusionsFabrique.fusion(locataire, premier, second));

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> resolution.survivant(locataire, premier));
    }

    /** Chaque composante obligatoire de la fusion, de son historique et de sa défusion refuse l'absence. */
    static Stream<Arguments> constructionsIncompletes() {
        LocataireId tenant = new LocataireId(UUID.randomUUID());
        PatientId un = new PatientId(UUID.randomUUID());
        PatientId deux = new PatientId(UUID.randomUUID());
        FusionPatients modele = FusionsFabrique.fusion(tenant, un, deux);
        FusionPatients.Defusion defusion = FusionsFabrique.defusion();
        FusionPatients.Application application = modele.historique().application();
        return Stream.of(
                Arguments.of("survivant", (ThrowingCallable) () -> new FusionPatients.Parties(null, deux)),
                Arguments.of("absorbé", (ThrowingCallable) () -> new FusionPatients.Parties(un, null)),
                Arguments.of("origine", (ThrowingCallable) () -> new FusionPatients.Application(null, FusionsFabrique.APPLIQUEE_LE)),
                Arguments.of("appliquée le", (ThrowingCallable) () -> new FusionPatients.Application(new OrigineFusion("ADT"), null)),
                Arguments.of("application", (ThrowingCallable) () -> new FusionPatients.Historique(null, Optional.empty())),
                Arguments.of("défusion", (ThrowingCallable) () -> new FusionPatients.Historique(application, null)),
                Arguments.of("défaite par", (ThrowingCallable) () -> new FusionPatients.Defusion(null, defusion.le(), defusion.motif())),
                Arguments.of("défaite le", (ThrowingCallable) () -> new FusionPatients.Defusion(defusion.par(), null, defusion.motif())),
                Arguments.of("motif", (ThrowingCallable) () -> new FusionPatients.Defusion(defusion.par(), defusion.le(), null)),
                Arguments.of("défusion à appliquer", (ThrowingCallable) () -> FusionsFabrique.fusion(tenant, un, deux).defaire(null)),
                Arguments.of("tenant", (ThrowingCallable) () -> new FusionPatients(null, modele.id(), modele.parties(), modele.historique())),
                Arguments.of("identifiant", (ThrowingCallable) () -> new FusionPatients(tenant, null, modele.parties(), modele.historique())),
                Arguments.of("parties", (ThrowingCallable) () -> new FusionPatients(tenant, modele.id(), null, modele.historique())),
                Arguments.of("historique", (ThrowingCallable) () -> new FusionPatients(tenant, modele.id(), modele.parties(), null)),
                Arguments.of("valeur de l'identifiant", (ThrowingCallable) () -> new FusionId(null)),
                Arguments.of("texte de l'origine", (ThrowingCallable) () -> new OrigineFusion(null)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("constructionsIncompletes")
    void doitExigerChaqueComposante(String composante, ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    @Test
    void doitBornerLOrigineA120Caracteres() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new OrigineFusion("A".repeat(121)));
    }

    @Test
    void doitAccepterUneOrigineDe120Caracteres() {
        // Act
        OrigineFusion origine = new OrigineFusion("A".repeat(120));

        // Assert
        assertThat(origine.texte()).hasSize(120);
    }

    @Test
    void doitBornerLeMotifDeDefusionA500Caracteres() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new MotifDefusion("A".repeat(501)));
    }

    @Test
    void doitNettoyerLeMotifDeDefusion() {
        // Act
        MotifDefusion motif = new MotifDefusion("  Erreur d'archives  ");

        // Assert
        assertThat(motif.texte()).isEqualTo("Erreur d'archives");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void doitRefuserUneOrigineVide(String texte) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new OrigineFusion(texte));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"  abc ", ""})
    void doitRefuserUnMotifDeDefusionTropCourt(String texte) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new MotifDefusion(texte));
    }

    @Test
    void doitTaireUneFusionIntrouvableSousUnCodeStable() {
        // Act
        FusionIntrouvable introuvable = new FusionIntrouvable();

        // Assert
        assertThat(introuvable.code()).isEqualTo("patient.fusion.introuvable");
    }
}
