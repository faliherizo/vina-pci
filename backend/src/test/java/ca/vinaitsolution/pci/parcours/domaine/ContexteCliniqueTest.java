package ca.vinaitsolution.pci.parcours.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteClinique;
import ca.vinaitsolution.pci.parcours.doublure.ParcoursFabrique;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Contexte clinique d'un séjour (ST-16 a, règle 1 ; ST-33, R-2 : type d'admission). */
class ContexteCliniqueTest {

    private static final CodeSource MED = new CodeSource("CLINIBASE", "MED");
    private static final ContexteClinique.Medecin DUPONT = new ContexteClinique.Medecin(new CodeSource("CLINIBASE", "M1"), "Dupont");
    private static final CodeSource ELECTIVE = new CodeSource("CLINIBASE", "E");
    private static final ContexteClinique.Diagnostic SEPSIS = new ContexteClinique.Diagnostic("A41.9", "Sepsis", "I10C");

    @Test
    void doitRemplacerLesValeursRecuesEtGarderLesAutres() {
        // Arrange
        ContexteClinique connu = new ContexteClinique(Optional.of(DUPONT), Optional.of(MED), Optional.empty(), Optional.of(SEPSIS),
                Optional.empty());
        ContexteClinique.Medecin martin = new ContexteClinique.Medecin(new CodeSource("CLINIBASE", "M2"), "Martin");

        // Act
        ContexteClinique complete = connu.completer(new ContexteClinique(Optional.of(martin), Optional.empty(),
                Optional.of(new CodeSource("CLINIBASE", "ORTHO")), Optional.empty(), Optional.empty()));

        // Assert
        assertThat(complete).isEqualTo(new ContexteClinique(Optional.of(martin), Optional.of(MED),
                Optional.of(new CodeSource("CLINIBASE", "ORTHO")), Optional.of(SEPSIS), Optional.empty()));
    }

    @Test
    void doitGarderToutesLesValeursConnuesSansRienRecevoir() {
        // Arrange
        CodeSource urgence = new CodeSource("CLINIBASE", "URG");
        ContexteClinique connu = new ContexteClinique(Optional.of(DUPONT), Optional.of(MED), Optional.of(urgence), Optional.of(SEPSIS),
                Optional.of(ELECTIVE));

        // Act
        ContexteClinique complete = connu.completer(ContexteClinique.VIDE);

        // Assert
        assertThat(complete).isEqualTo(connu);
    }

    @Test
    void doitMasquerLeDiagnosticDansSaRepresentationTextuelle() {
        // Arrange
        ContexteClinique connu = new ContexteClinique(Optional.of(DUPONT), Optional.of(MED), Optional.empty(), Optional.of(SEPSIS),
                Optional.empty());

        // Act
        String texte = connu.toString();

        // Assert
        assertThat(texte).isEqualTo("ContexteClinique[diagnostic=***]");
        assertThat(SEPSIS).hasToString("Diagnostic[***]");
    }

    @Test
    void doitRemplacerLeTypeDAdmissionParLaValeurRecue() {
        // Arrange
        ContexteClinique connu = ContexteClinique.VIDE.completer(new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(new CodeSource("CLINIBASE", "U"))));

        // Act
        ContexteClinique complete = connu.completer(new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(ELECTIVE)));

        // Assert
        assertThat(complete.typeAdmission()).contains(ELECTIVE);
    }

    @Test
    void doitConserverLeTypeDAdmissionSansValeurRecue() {
        // Arrange
        ContexteClinique connu = new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(ELECTIVE));

        // Act
        ContexteClinique complete = connu.completer(new ContexteClinique(Optional.of(DUPONT), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty()));

        // Assert
        assertThat(complete.typeAdmission()).contains(ELECTIVE);
    }

    @Test
    void doitCompleterLeContexteDUnSejour() {
        // Arrange
        Sejour sejour = ParcoursFabrique.sejour(new LocataireId(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()), "V-1");

        // Act
        sejour.completerContexte(new ContexteClinique(Optional.empty(), Optional.of(MED), Optional.empty(), Optional.empty(), Optional.empty()));

        // Assert
        assertThat(sejour.clinique().specialite()).contains(MED);
    }

    @Test
    void doitTaireLeDiagnosticDansLesTraces() {
        // Act
        String trace = new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(SEPSIS), Optional.empty())
                + " " + SEPSIS;

        // Assert
        assertThat(trace).doesNotContain("A41.9", "Sepsis");
    }

    static Stream<ThrowingCallable> valeursIncompletes() {
        return Stream.of(() -> new CodeSource(null, "x"), () -> new CodeSource("s", null),
                () -> new ContexteClinique(null, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()),
                () -> new ContexteClinique(Optional.empty(), null, Optional.empty(), Optional.empty(), Optional.empty()),
                () -> new ContexteClinique(Optional.empty(), Optional.empty(), null, Optional.empty(), Optional.empty()),
                () -> new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), null, Optional.empty()),
                () -> new ContexteClinique(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), null),
                () -> new ContexteClinique.Medecin(null, ""), () -> new ContexteClinique.Medecin(MED, null),
                () -> new ContexteClinique.Diagnostic(null, "", ""), () -> new ContexteClinique.Diagnostic("", null, ""),
                () -> new ContexteClinique.Diagnostic("", "", null),
                () -> ParcoursFabrique.sejour(new LocataireId(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()), "V-1").completerContexte(null));
    }

    @ParameterizedTest
    @MethodSource("valeursIncompletes")
    void doitExigerChaqueElement(ThrowingCallable creation) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(creation);
    }
}
