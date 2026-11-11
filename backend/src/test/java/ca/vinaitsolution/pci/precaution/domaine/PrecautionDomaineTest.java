package ca.vinaitsolution.pci.precaution.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionDejaLevee;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Cycle de vie d'une précaution et paramètres du tenant (ST-04, règles 2, 3, 7 ; CA-6). */
class PrecautionDomaineTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final Precaution precaution = PrecautionFabrique.precaution(locataire, new PatientRef(UUID.randomUUID()),
            new InstallationRef(UUID.randomUUID()));

    @Test
    void doitDeclarerUnePrecautionActive() {
        // Act
        boolean active = precaution.estActive();

        // Assert
        assertThat(active).isTrue();
        assertThat(precaution.levee()).isEmpty();
        assertThat(precaution.locataire()).isEqualTo(locataire);
    }

    @Test
    void doitLeverLaPrecaution() {
        // Act
        precaution.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(2), PrecautionFabrique.NEGATIVATION));

        // Assert
        assertThat(precaution.estActive()).isFalse();
        assertThat(precaution.levee()).contains(new Levee(PrecautionFabrique.DEBUT.plusDays(2), PrecautionFabrique.NEGATIVATION));
    }

    @Test
    void doitAccepterUneLeveeAuMomentDuDebut() {
        // Act
        precaution.lever(new Levee(PrecautionFabrique.DEBUT, PrecautionFabrique.NEGATIVATION));

        // Assert
        assertThat(precaution.estActive()).isFalse();
    }

    @Test
    void doitRefuserUneFinAnterieureAuDebut() {
        // Arrange
        Levee anterieure = new Levee(PrecautionFabrique.DEBUT.minusMinutes(1), PrecautionFabrique.NEGATIVATION);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> precaution.lever(anterieure))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("fin", "precaution.periode-invalide"));
    }

    @Test
    void doitRefuserUneSecondeLevee() {
        // Arrange
        precaution.lever(new Levee(PrecautionFabrique.DEBUT.plusDays(1), PrecautionFabrique.NEGATIVATION));
        Levee seconde = new Levee(PrecautionFabrique.DEBUT.plusDays(2), PrecautionFabrique.NEGATIVATION);

        // Act & Assert
        assertThatExceptionOfType(PrecautionDejaLevee.class).isThrownBy(() -> precaution.lever(seconde))
                .extracting(PrecautionDejaLevee::code).isEqualTo("precaution.deja-levee");
    }

    @Test
    void doitRefuserDeReconstruireUneLeveeIncoherente() {
        // Arrange
        Declaration declaration = precaution.declaration();
        Optional<Levee> incoherente = Optional.of(new Levee(PrecautionFabrique.DEBUT.minusDays(1),
                PrecautionFabrique.NEGATIVATION));
        PrecautionId id = precaution.id();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> new Precaution(id, locataire, declaration, incoherente));
    }

    @Test
    void doitTrouverLeCatalogueDesigneDeChaqueRole() {
        // Arrange
        CatalogueRef types = new CatalogueRef(UUID.randomUUID());
        CatalogueRef motifs = new CatalogueRef(UUID.randomUUID());
        CatalogueRef levees = new CatalogueRef(UUID.randomUUID());
        ParametresPrecaution parametres = ParametresPrecaution.initiaux(locataire);

        // Act
        parametres.designer(new ParametresPrecaution.Designation(Optional.of(types), Optional.of(motifs), Optional.of(levees)));

        // Assert
        assertThat(parametres.designation().catalogue(RolePrecaution.TYPE)).contains(types);
        assertThat(parametres.designation().catalogue(RolePrecaution.MOTIF)).contains(motifs);
        assertThat(parametres.designation().catalogue(RolePrecaution.MOTIF_LEVEE)).contains(levees);
        assertThat(parametres.locataire()).isEqualTo(locataire);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("roles")
    void doitDecrireLeChampEtLesCodesDeChaqueRole(RolePrecaution role, String champ, String requis, String inconnu) {
        // Act
        String champDuRole = role.champ();

        // Assert
        assertThat(champDuRole).isEqualTo(champ);
        assertThat(role.requis()).isEqualTo(requis);
        assertThat(role.inconnu()).isEqualTo(inconnu);
    }

    static Stream<Arguments> roles() {
        return Stream.of(
                Arguments.of(RolePrecaution.TYPE, "typeId", "precaution.type-requis", "precaution.type-inconnu"),
                Arguments.of(RolePrecaution.MOTIF, "motifId", "precaution.motif-requis", "precaution.motif-inconnu"),
                Arguments.of(RolePrecaution.MOTIF_LEVEE, "motifLevee", "precaution.motif-levee-requis",
                        "precaution.motif-levee-inconnu"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("permissions")
    void doitPorterLeCodeDeChaquePermission(PermissionPrecaution permission, String code) {
        // Act
        String porte = permission.code();

        // Assert
        assertThat(porte).isEqualTo(code);
    }

    static Stream<Arguments> permissions() {
        return Stream.of(Arguments.of(PermissionPrecaution.LIRE, "precaution.lire"),
                Arguments.of(PermissionPrecaution.GERER, "precaution.gerer"),
                Arguments.of(PermissionPrecaution.ADMINISTRER, "precaution.administrer"));
    }

    @Test
    void doitPorterLesCodesDesRessourcesIntrouvables() {
        // Act
        String precautionIntrouvable = new PrecautionIntrouvable().code();

        // Assert
        assertThat(precautionIntrouvable).isEqualTo("precaution.introuvable");
        assertThat(new PatientInconnu().code()).isEqualTo("precaution.patient-introuvable");
    }

    @ParameterizedTest(name = "{index}")
    @MethodSource("nullites")
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        InstallationRef installation = new InstallationRef(UUID.randomUUID());
        Declaration declaration = PrecautionFabrique.declaration(patient, installation, PrecautionFabrique.DEBUT);
        Declaration.Motivation motivation = declaration.motivation();
        PrecautionId id = new PrecautionId(UUID.randomUUID());
        ParametresPrecaution.Designation designation = ParametresPrecaution.initiaux(locataire).designation();
        return Stream.of(() -> new PrecautionId(null), () -> new PatientRef(null), () -> new InstallationRef(null),
                () -> new ValeurRef(null), () -> new CatalogueRef(null),
                () -> new Declaration(null, installation, motivation, PrecautionFabrique.DEBUT),
                () -> new Declaration(patient, null, motivation, PrecautionFabrique.DEBUT),
                () -> new Declaration(patient, installation, null, PrecautionFabrique.DEBUT),
                () -> new Declaration(patient, installation, motivation, null),
                () -> new Declaration.Motivation(null, PrecautionFabrique.COLONISATION),
                () -> new Declaration.Motivation(PrecautionFabrique.CONTACT, null),
                () -> new Levee(null, PrecautionFabrique.NEGATIVATION),
                () -> new Levee(PrecautionFabrique.DEBUT, null),
                () -> new Precaution(null, locataire, declaration, Optional.empty()),
                () -> new Precaution(id, null, declaration, Optional.empty()),
                () -> new Precaution(id, locataire, null, Optional.empty()),
                () -> new Precaution(id, locataire, declaration, null),
                () -> new ParametresPrecaution.Designation(null, Optional.empty(), Optional.empty()),
                () -> new ParametresPrecaution.Designation(Optional.empty(), null, Optional.empty()),
                () -> new ParametresPrecaution.Designation(Optional.empty(), Optional.empty(), null),
                () -> new ParametresPrecaution(null, designation),
                () -> new ParametresPrecaution(locataire, null),
                () -> ParametresPrecaution.initiaux(locataire).designer(null));
    }
}
