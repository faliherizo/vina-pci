package ca.vinaitsolution.pci.eclosion.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasDejaRattache;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasTropNombreux;
import ca.vinaitsolution.pci.eclosion.domaine.exception.ClotureAnterieureDernierCas;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionCloturee;
import ca.vinaitsolution.pci.eclosion.domaine.service.DetecteurRegroupements;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasObserve;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CourbeEpidemique;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SignalRegroupement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.eclosion.doublure.EclosionFabrique;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static ca.vinaitsolution.pci.eclosion.doublure.EclosionFabrique.GASTRO;
import static ca.vinaitsolution.pci.eclosion.doublure.EclosionFabrique.GATINEAU;
import static ca.vinaitsolution.pci.eclosion.doublure.EclosionFabrique.HULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Éclosion, signal de regroupement et courbe épidémique (ST-06, règles 1 à 6 ; CA-1 à CA-4). */
class EclosionDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-12");

    @Test
    void doitRattacherUnCasEnTracantAuteurEtJustification() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Rattachement rattachement = EclosionFabrique.rattachement(new CasRef(UUID.randomUUID()));

        // Act
        eclosion.rattacher(rattachement);

        // Assert
        assertThat(eclosion.suivi().rattachements()).containsExactly(rattachement);
        assertThat(eclosion.cas()).containsExactly(rattachement.cas());
        assertThat(eclosion.suivi().version()).isEqualTo(1);
        assertThat(eclosion.versionLue()).isZero();
    }

    @Test
    void doitRefuserDeRattacherDeuxFoisLeMemeCas() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        CasRef cas = new CasRef(UUID.randomUUID());
        eclosion.rattacher(EclosionFabrique.rattachement(cas));

        // Act & Assert
        assertThatExceptionOfType(CasDejaRattache.class).isThrownBy(() -> eclosion.rattacher(EclosionFabrique.rattachement(cas)));
    }

    @Test
    void doitBornerLeNombreDeCasDUneEclosion() {
        // Arrange
        Eclosion eclosion = new Eclosion(new Eclosion.Identite(EclosionFabrique.eclosion(LOCATAIRE).id(), LOCATAIRE),
                EclosionFabrique.eclosion(LOCATAIRE).ouverture(), EclosionFabrique.perimetre(HULL), new Eclosion.Suivi(
                IntStream.range(0, Eclosion.MAXIMUM_CAS).mapToObj(rang -> EclosionFabrique.rattachement(new CasRef(UUID.randomUUID())))
                        .toList(), Optional.empty(), 1));

        // Act & Assert
        assertThatExceptionOfType(CasTropNombreux.class)
                .isThrownBy(() -> eclosion.rattacher(EclosionFabrique.rattachement(new CasRef(UUID.randomUUID()))));
    }

    @Test
    void doitAjusterLieuxEtMesuresDUneEclosionOuverte() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Eclosion.Perimetre elargi = new Eclosion.Perimetre(Set.of(HULL, GATINEAU), Set.of());

        // Act
        eclosion.ajuster(elargi);

        // Assert
        assertThat(eclosion.perimetre()).isEqualTo(elargi);
        assertThat(eclosion.suivi().version()).isEqualTo(1);
    }

    @Test
    void doitCloturerAuDernierCasOuApres() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Cloture cloture = new Cloture(LocalDate.parse("2026-03-10"), EclosionFabrique.CONSEILLERE);

        // Act
        eclosion.cloturer(cloture, Optional.of(LocalDate.parse("2026-03-10")));

        // Assert
        assertThat(eclosion.estOuverte()).isFalse();
        assertThat(eclosion.suivi().cloture()).contains(cloture);
        assertThat(eclosion.suivi().version()).isEqualTo(1);
    }

    @Test
    void doitRefuserUneClotureAnterieureAuDernierCas() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Cloture auCinq = new Cloture(LocalDate.parse("2026-03-05"), EclosionFabrique.CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ClotureAnterieureDernierCas.class)
                .isThrownBy(() -> eclosion.cloturer(auCinq, Optional.of(LocalDate.parse("2026-03-10"))))
                .extracting(ClotureAnterieureDernierCas::code).isEqualTo("eclosion.cloture.anterieure-dernier-cas");
    }

    @Test
    void doitRefuserUneClotureAnterieureAuDebutDeLEclosion() {
        // Arrange
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Cloture avant = new Cloture(EclosionFabrique.DEBUT.minusDays(1), EclosionFabrique.CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> eclosion.cloturer(avant, Optional.empty()))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting("champ").containsExactly("fin"));
    }

    static Stream<ThrowingCallable> modificationsApresCloture() {
        Eclosion eclosion = EclosionFabrique.eclosion(LOCATAIRE);
        Cloture cloture = new Cloture(EclosionFabrique.DEBUT, EclosionFabrique.CONSEILLERE);
        eclosion.cloturer(cloture, Optional.empty());
        return Stream.of(() -> eclosion.ajuster(EclosionFabrique.perimetre(GATINEAU)),
                () -> eclosion.rattacher(EclosionFabrique.rattachement(new CasRef(UUID.randomUUID()))),
                () -> eclosion.cloturer(cloture, Optional.empty()));
    }

    @ParameterizedTest
    @MethodSource("modificationsApresCloture")
    void doitFigerUneEclosionCloturee(ThrowingCallable modification) {
        // Act & Assert
        assertThatExceptionOfType(EclosionCloturee.class).isThrownBy(modification);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ECL 01", "ECL/01", "ABCDEFGHIJKLMNOPQRSTUVWXYZ012345"})
    void doitRefuserUnNumeroMalForme(String texte) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new NumeroEclosion(texte));
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "51, 1", "2, 0", "2, 15"})
    void doitRefuserUneRegleDeSignalHorsBornes(int seuil, int fenetre) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new RegleSignal(GASTRO, seuil, fenetre));
    }

    static Stream<ThrowingCallable> valeursInvalides() {
        RegleSignal regle = new RegleSignal(GASTRO, 3, 2);
        return Stream.of(() -> new ReglesSignal(List.of(regle, new RegleSignal(GASTRO, 4, 7))),
                () -> new ReglesSignal(Collections.nCopies(ReglesSignal.MAXIMUM + 1, regle)),
                () -> new Eclosion.Perimetre(Set.of(), Set.of()),
                () -> new Rattachement(new CasRef(UUID.randomUUID()), " ", EclosionFabrique.CONSEILLERE),
                () -> new Rattachement(new CasRef(UUID.randomUUID()), "x".repeat(Rattachement.LONGUEUR_MAXIMALE + 1),
                        EclosionFabrique.CONSEILLERE));
    }

    @ParameterizedTest
    @MethodSource("valeursInvalides")
    void doitRefuserUneValeurInvalide(ThrowingCallable construction) {
        // Act & Assert
        assertThatExceptionOfType(RuntimeException.class).isThrownBy(construction);
    }

    @Test
    void doitTracerLaCourbeEpidemiqueJoursSansCasCompris() {
        // Arrange
        List<LocalDate> debuts = List.of(LocalDate.parse("2026-03-03"), LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-03"));

        // Act
        CourbeEpidemique courbe = CourbeEpidemique.de(debuts);

        // Assert
        assertThat(courbe.points()).extracting(CourbeEpidemique.Point::nombre).containsExactly(1L, 0L, 2L);
        assertThat(courbe.points().getFirst().jour()).isEqualTo(LocalDate.parse("2026-03-01"));
        assertThat(CourbeEpidemique.de(List.of()).points()).isEmpty();
    }

    @Test
    void doitSignalerTroisCasDuProgrammeDansLaFenetreSansCreerDEclosion() {
        // Arrange
        CasObserve hier = EclosionFabrique.cas(HULL, AUJOURDHUI.minusDays(1));
        CasObserve aujourdhui = EclosionFabrique.cas(HULL, AUJOURDHUI);
        CasObserve aussi = EclosionFabrique.cas(HULL, AUJOURDHUI);
        CasObserve rattache = EclosionFabrique.cas(HULL, AUJOURDHUI);
        List<CasObserve> cas = List.of(hier, aujourdhui, aussi, rattache, EclosionFabrique.cas(HULL, AUJOURDHUI.minusDays(2)),
                EclosionFabrique.cas(HULL, AUJOURDHUI.plusDays(1)), EclosionFabrique.cas(GATINEAU, AUJOURDHUI),
                new CasObserve(new CasRef(UUID.randomUUID()), GASTRO, Optional.empty(), AUJOURDHUI),
                new CasObserve(new CasRef(UUID.randomUUID()), new ValeurRef(UUID.randomUUID()), Optional.of(HULL), AUJOURDHUI));
        RegleSignal regle = new RegleSignal(GASTRO, 3, 2);

        // Act
        List<SignalRegroupement> signaux = DetecteurRegroupements.detecter(new ReglesSignal(List.of(regle)), cas,
                Set.of(rattache.cas()), AUJOURDHUI);

        // Assert
        assertThat(signaux).singleElement().satisfies(signal -> {
            assertThat(signal.installation()).isEqualTo(HULL);
            assertThat(signal.regle()).isEqualTo(regle);
            assertThat(signal.cas()).containsExactlyInAnyOrder(hier.cas(), aujourdhui.cas(), aussi.cas());
            assertThat(signal.cas().getFirst()).isEqualTo(hier.cas());
        });
    }

    @Test
    void doitOrdonnerLesSignauxParInstallation() {
        // Arrange
        List<CasObserve> cas = Stream.of(GATINEAU, HULL, GATINEAU, HULL).map(lieu -> EclosionFabrique.cas(lieu, AUJOURDHUI)).toList();

        // Act
        List<SignalRegroupement> signaux = DetecteurRegroupements.detecter(new ReglesSignal(List.of(new RegleSignal(GASTRO, 2, 1))),
                cas, Set.of(), AUJOURDHUI);

        // Assert
        assertThat(signaux).extracting(SignalRegroupement::installation).containsExactly(HULL, GATINEAU);
    }

    @Test
    void doitConserverLesReglesSiLeCatalogueDesProgrammesEstInchange() {
        // Arrange
        CatalogueRef programmes = new CatalogueRef(UUID.randomUUID());
        ParametresEclosion parametres = ParametresEclosion.initiaux(LOCATAIRE);
        parametres.designer(designation(Optional.of(programmes)));
        parametres.definir(new ReglesSignal(List.of(new RegleSignal(GASTRO, 3, 2))));

        // Act
        parametres.designer(designation(Optional.of(programmes)));

        // Assert
        assertThat(parametres.regles().regles()).hasSize(1);
        assertThat(parametres.locataire()).isEqualTo(LOCATAIRE);
    }

    @Test
    void doitEffacerLesReglesQuandLeCatalogueDesProgrammesChange() {
        // Arrange
        ParametresEclosion parametres = ParametresEclosion.initiaux(LOCATAIRE);
        parametres.definir(new ReglesSignal(List.of(new RegleSignal(GASTRO, 3, 2))));

        // Act
        parametres.designer(designation(Optional.of(new CatalogueRef(UUID.randomUUID()))));

        // Assert
        assertThat(parametres.regles()).isEqualTo(ReglesSignal.AUCUNE);
    }

    /** ST-50, R-10 : une éclosion reprise clôturée garde son état historique, sans cas, en version 0, avec son système source. */
    @Test
    void doitReprendreUneEclosionClotureeDansSonEtatHistorique() {
        // Act
        Eclosion reprise = EclosionFabrique.reprise(LOCATAIRE, Optional.of(LocalDate.parse("2026-03-10")));

        // Assert
        assertThat(reprise.estOuverte()).isFalse();
        assertThat(reprise.ouverture().reprisDe()).contains(EclosionFabrique.SPI);
        assertThat(reprise.suivi()).isEqualTo(new Eclosion.Suivi(List.of(),
                Optional.of(new Cloture(LocalDate.parse("2026-03-10"), EclosionFabrique.CONSEILLERE)), 0));
    }

    /** ST-50, R-10 : une éclosion reprise ouverte se gère ensuite comme une autre ; ses actes nouveaux incrémentent sa version. */
    @Test
    void doitGererUneEclosionRepriseOuverteCommeUneAutre() {
        // Arrange
        Eclosion reprise = EclosionFabrique.reprise(LOCATAIRE, Optional.empty());

        // Act
        reprise.rattacher(EclosionFabrique.rattachement(new CasRef(UUID.randomUUID())));

        // Assert
        assertThat(reprise.estOuverte()).isTrue();
        assertThat(reprise.cas()).hasSize(1);
        assertThat(reprise.suivi().version()).isEqualTo(1);
    }

    @Test
    void doitOuvrirUneEclosionDansLaPlateformeSansSystemeSource() {
        // Act
        Eclosion ouverte = EclosionFabrique.eclosion(LOCATAIRE);

        // Assert
        assertThat(ouverte.ouverture().reprisDe()).isEmpty();
    }

    /** ST-50 : une ouverture qui porte un système source ne s'ouvre pas dans la plateforme ; elle se reprend. */
    @Test
    void doitRefuserDOuvrirUneEclosionQuiPorteUnSystemeSource() {
        // Arrange
        Eclosion reprise = EclosionFabrique.reprise(LOCATAIRE, Optional.empty());
        Eclosion.Identite identite = new Eclosion.Identite(reprise.id(), LOCATAIRE);

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> Eclosion.ouvrir(identite, reprise.ouverture(), reprise.perimetre()))
                .withMessage(Eclosion.ORIGINE_INCOHERENTE);
    }

    @Test
    void doitRefuserDeReprendreUneEclosionClotureeAvantSonDebut() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> EclosionFabrique.reprise(LOCATAIRE, Optional.of(EclosionFabrique.DEBUT.minusDays(1))))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting("code")
                        .containsExactly("eclosion.cloture.fin-anterieure-debut"));
    }

    @Test
    void doitExigerLeSystemeSourceDUneEclosionReprise() {
        // Arrange
        Eclosion saisie = EclosionFabrique.eclosion(LOCATAIRE);
        Eclosion.Identite identite = new Eclosion.Identite(saisie.id(), LOCATAIRE);

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> Eclosion.reprendre(identite, saisie.ouverture(), saisie.perimetre(),
                Optional.empty())).withMessage(Eclosion.ORIGINE_INCOHERENTE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "SPI-0123456789-0123456789-ABCDE"})
    void doitRefuserUnSystemeSourceVideOuTropLong(String texte) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new SystemeSource(texte));
    }

    @Test
    void doitAdmettreUnSystemeSourceDeTrenteCaracteres() {
        // Act
        SystemeSource systeme = new SystemeSource("S".repeat(SystemeSource.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(systeme.valeur()).hasSize(30);
    }

    static Stream<ThrowingCallable> ouverturesIncompletes() {
        NumeroEclosion numero = new NumeroEclosion("ECL-1");
        return Stream.of(() -> new SystemeSource(null),
                () -> new Eclosion.Ouverture(numero, GASTRO, Optional.empty(), EclosionFabrique.DEBUT, EclosionFabrique.CONSEILLERE, null));
    }

    @ParameterizedTest
    @MethodSource("ouverturesIncompletes")
    void doitRefuserUneOuvertureSansOrigineDeclaree(ThrowingCallable construction) {
        // Act & Assert
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(construction);
    }

    @Test
    void doitPublierLesCodesDePermission() {
        // Act
        List<String> codes = Arrays.stream(PermissionEclosion.values()).map(PermissionEclosion::code).toList();

        // Assert
        assertThat(codes).containsExactly("eclosion.lire", "eclosion.gerer", "eclosion.administrer");
    }

    private static ParametresEclosion.Designation designation(Optional<CatalogueRef> programmes) {
        return new ParametresEclosion.Designation(Optional.empty(), Optional.empty(), Optional.empty(), programmes);
    }
}
