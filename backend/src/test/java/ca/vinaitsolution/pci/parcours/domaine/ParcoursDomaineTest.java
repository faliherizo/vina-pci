package ca.vinaitsolution.pci.parcours.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.exception.ChronologieInvalide;
import ca.vinaitsolution.pci.parcours.domaine.exception.SejourClos;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.parcours.doublure.ParcoursFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Invariants du séjour (ST-01, règles 3 et 5) : admission d'abord, chronologie croissante, rien après la sortie. */
class ParcoursDomaineTest {

    private static final LocalDateTime ADMISSION = ParcoursFabrique.ADMISSION;
    private final Sejour sejour = ParcoursFabrique.sejour(new LocataireId(UUID.randomUUID()),
            new InstallationRef(UUID.randomUUID()), "V-1001");

    @Test
    void doitOuvrirLeSejourParUneAdmission() {
        // Act
        Sejour.Historique historique = sejour.historique();

        // Assert
        assertThat(historique.mouvements()).singleElement().extracting(Mouvement::nature).isEqualTo(NatureMouvement.ADMISSION);
        assertThat(historique.sortie()).isEmpty();
    }

    @Test
    void doitForcerLaNatureAdmissionDuPremierMouvement() {
        // Arrange
        Mouvement transfert = new Mouvement(new UniteRef(UUID.randomUUID()), ADMISSION, NatureMouvement.TRANSFERT);

        // Act
        Sejour admis = Sejour.admettre(new SejourId(UUID.randomUUID()), new LocataireId(UUID.randomUUID()),
                sejour.contexte(), transfert);

        // Assert
        assertThat(admis.historique().mouvements().getFirst().nature()).isEqualTo(NatureMouvement.ADMISSION);
    }

    @Test
    void doitAjouterUnTransfertALaSuiteDeLAdmission() {
        // Arrange
        UniteRef unite = new UniteRef(UUID.randomUUID());

        // Act
        sejour.transferer(unite, ADMISSION.plusHours(4));

        // Assert
        assertThat(sejour.historique().mouvements()).hasSize(2).last()
                .isEqualTo(new Mouvement(unite, ADMISSION.plusHours(4), NatureMouvement.TRANSFERT));
    }

    @Test
    void doitAccepterUnTransfertAuMemeMomentQueLeDernierMouvement() {
        // Act
        sejour.transferer(new UniteRef(UUID.randomUUID()), ADMISSION);

        // Assert
        assertThat(sejour.historique().mouvements()).hasSize(2);
    }

    @Test
    void doitRefuserUnTransfertAnterieurAuDernierMouvement() {
        // Act & Assert
        assertThatExceptionOfType(ChronologieInvalide.class)
                .isThrownBy(() -> sejour.transferer(new UniteRef(UUID.randomUUID()), ADMISSION.minusMinutes(1)));
    }

    @Test
    void doitClorePuisRefuserToutMouvement() {
        // Arrange
        sejour.sortir(ADMISSION.plusDays(2));

        // Act & Assert
        assertThatExceptionOfType(SejourClos.class)
                .isThrownBy(() -> sejour.transferer(new UniteRef(UUID.randomUUID()), ADMISSION.plusDays(3)));
    }

    @Test
    void doitRefuserUneSecondeSortie() {
        // Arrange
        sejour.sortir(ADMISSION.plusDays(2));

        // Act & Assert
        assertThatExceptionOfType(SejourClos.class).isThrownBy(() -> sejour.sortir(ADMISSION.plusDays(3)));
    }

    @Test
    void doitRefuserUneSortieAnterieureAuDernierMouvement() {
        // Act & Assert
        assertThatExceptionOfType(ChronologieInvalide.class).isThrownBy(() -> sejour.sortir(ADMISSION.minusDays(1)));
    }

    @Test
    void doitConsignerLaSortie() {
        // Act
        sejour.sortir(ADMISSION.plusDays(2));

        // Assert
        assertThat(sejour.historique().sortie()).contains(ADMISSION.plusDays(2));
    }

    @Test
    void doitRefuserUnHistoriqueSansMouvement() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Sejour.Historique(List.of(), Optional.empty()));
    }

    @Test
    void doitRefuserUnHistoriqueQuiNeCommencePasParUneAdmission() {
        // Arrange
        List<Mouvement> mouvements = List.of(new Mouvement(new UniteRef(UUID.randomUUID()), ADMISSION,
                NatureMouvement.TRANSFERT));

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new Sejour.Historique(mouvements, Optional.empty()));
    }

    @Test
    void doitRefuserUnHistoriqueSansSortieExplicite() {
        // Arrange
        List<Mouvement> mouvements = sejour.historique().mouvements();

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new Sejour.Historique(mouvements, null));
    }

    @ParameterizedTest
    @MethodSource("constructionsIncompletes")
    void doitExigerChaqueElement(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> constructionsIncompletes() {
        Sejour sejour = ParcoursFabrique.sejour(new LocataireId(UUID.randomUUID()), new InstallationRef(UUID.randomUUID()),
                "V-1");
        Sejour.Historique historique = sejour.historique();
        ContexteSejour contexte = sejour.contexte();
        UniteRef unite = new UniteRef(UUID.randomUUID());
        return Stream.of(
                () -> new Sejour(null, sejour.locataire(), contexte, historique),
                () -> new Sejour(sejour.id(), null, contexte, historique),
                () -> new Sejour(sejour.id(), sejour.locataire(), null, historique),
                () -> new ContexteSejour(null, contexte.installation(), contexte.numero()),
                () -> new ContexteSejour(contexte.patient(), null, contexte.numero()),
                () -> new ContexteSejour(contexte.patient(), contexte.installation(), null),
                () -> new Mouvement(null, ADMISSION, NatureMouvement.ADMISSION),
                () -> new Mouvement(unite, null, NatureMouvement.ADMISSION),
                () -> new Mouvement(unite, ADMISSION, null),
                () -> new PatientRef(null),
                () -> new InstallationRef(null),
                () -> new UniteRef(null),
                () -> new SejourId(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"V 1001", "V-1234567890123456789012345678901", "é"})
    void doitRefuserUnNumeroDeVisiteInvalide(String valeur) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new NumeroVisite(valeur))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("numeroVisite", "parcours.sejour.numero-invalide"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "V-1001", "123456789012345678901234567890"})
    void doitAccepterUnNumeroDeVisiteImprimable(String valeur) {
        // Act
        NumeroVisite numero = new NumeroVisite(valeur);

        // Assert
        assertThat(numero.valeur()).isEqualTo(valeur);
    }
}
