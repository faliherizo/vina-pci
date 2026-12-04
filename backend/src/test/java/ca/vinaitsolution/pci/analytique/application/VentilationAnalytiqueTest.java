package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.ExerciceIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Taux ventilés (ST-16 b) : par médecin (CA-5), par spécialité avec cas non attribués (CA-9), par période financière (CA-7). */
class VentilationAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));
    private static final ValeurAxeVue TREMBLAY = new ValeurAxeVue("CLINIBASE|M1", "M1", Optional.of("Tremblay"), Map.of());
    private static final ValeurAxeVue GAGNON = new ValeurAxeVue("CLINIBASE|M2", "M2", Optional.of("Gagnon"), Map.of());
    private static final ValeurAxeVue MEDECINE = new ValeurAxeVue("CLINIBASE|MED", "MED", Optional.empty(),
            Map.of("fr-CA", "Médecine interne"));
    private static final ValeurAxeVue CHIRURGIE = new ValeurAxeVue("CLINIBASE|CHIR", "CHIR", Optional.empty(), Map.of());

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();

    @Test
    void doitVentilerParMedecinSurLesPatientsJoursDeSesSejours() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        casAuSejour(LocalDate.parse("2026-03-02"), AxeSejourVue.MEDECIN, TREMBLAY, 2);
        casAuSejour(LocalDate.parse("2026-03-05"), AxeSejourVue.MEDECIN, GAGNON, 3);
        montage.sejours.presence(AxeSejourVue.MEDECIN, TREMBLAY, 400);
        montage.sejours.presence(AxeSejourVue.MEDECIN, GAGNON, 600);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "MEDECIN", Optional.empty()));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("MEDECIN");
            assertThat(vue.nonAttribues()).isZero();
            assertThat(vue.lignes()).extracting(LigneVentileeVue::calcul).containsExactly(
                    new ResultatIndicateurVue.Calcul(2, 400, Optional.of(new BigDecimal("5.00"))),
                    new ResultatIndicateurVue.Calcul(3, 600, Optional.of(new BigDecimal("5.00"))));
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().nom()).containsExactly(Optional.of("Tremblay"), Optional.of("Gagnon"));
            assertThat(vue.global().calcul().numerateur()).isEqualTo(5);
        });
    }

    @Test
    void doitCompterNonAttribuesLesCasSansSejourOuSansValeur() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        casAuSejour(LocalDate.parse("2026-03-02"), AxeSejourVue.SPECIALITE, MEDECINE, 1);
        cas(LocalDate.parse("2026-03-03"));
        montage.voisins.sejourDuCas(cas(LocalDate.parse("2026-03-04")), UUID.randomUUID());
        montage.sejours.presence(AxeSejourVue.SPECIALITE, MEDECINE, 250);
        montage.sejours.presence(AxeSejourVue.SPECIALITE, CHIRURGIE, 100);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "SPECIALITE", Optional.empty()));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.nonAttribues()).isEqualTo(2);
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle()).containsExactly("CLINIBASE|CHIR", "CLINIBASE|MED");
            assertThat(vue.lignes().getFirst().calcul()).isEqualTo(new ResultatIndicateurVue.Calcul(0, 100, Optional.of(new BigDecimal("0.00"))));
            assertThat(vue.lignes().getLast().valeur().libelles()).containsEntry("fr-CA", "Médecine interne");
            assertThat(vue.global().calcul().numerateur()).isEqualTo(3);
        });
    }

    @Test
    void doitRendreNonCalculableUneValeurSansPatientsJours() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        casAuSejour(LocalDate.parse("2026-03-02"), AxeSejourVue.SPECIALITE, CHIRURGIE, 1);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "SPECIALITE", Optional.empty()));

        // Assert
        assertThat(resultat).get().extracting(vue -> vue.lignes().getFirst().calcul())
                .isEqualTo(new ResultatIndicateurVue.Calcul(1, 0, Optional.empty()));
    }

    @Test
    void doitVentilerParPeriodeFinanciereAvecLaLigneExercice() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        ExerciceId exercice = montage.definitionExercice().traiter(new DefinirExerciceCommande(locataire, Optional.of("2026-2027"),
                StrategieGenerationPeriodes.TREIZE_PERIODES.generer(LocalDate.parse("2026-04-01")).stream()
                        .map(bornes -> new DefinirExerciceCommande.PeriodeSaisie(Optional.of(bornes.debut()), Optional.of(bornes.fin())))
                        .toList()));
        cas(LocalDate.parse("2026-04-02"));
        cas(LocalDate.parse("2026-05-01"));
        cas(LocalDate.parse("2027-03-31"));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "PERIODE_FINANCIERE",
                Optional.of(exercice.valeur())));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.lignes()).hasSize(13);
            assertThat(vue.lignes()).extracting(ligne -> ligne.calcul().numerateur())
                    .containsExactly(1L, 1L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 1L);
            assertThat(vue.lignes().getLast().valeur().periode()).get().satisfies(periode -> {
                assertThat(periode.numero()).isEqualTo(13);
                assertThat(periode.fin()).isEqualTo(LocalDate.parse("2027-03-31"));
            });
            assertThat(vue.global().calcul().numerateur()).isEqualTo(3);
            assertThat(vue.global().debut()).isEqualTo(LocalDate.parse("2026-04-01"));
        });
    }

    @Test
    void doitRefuserLaVentilationParMedecinHorsDeSaPortee() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        montage.portee.medecin(Set.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "MEDECIN", Optional.empty())));
    }

    @Test
    void doitRefuserUnAxeInconnu() {
        // Arrange
        IndicateurId id = creer(montage.formule());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "TYPE_SOINS", Optional.empty())))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("axe", "analytique.ventilation.axe-inconnu")));
    }

    @Test
    void doitExigerLInstallation() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        CalculerIndicateurRequete sansInstallation = new CalculerIndicateurRequete(locataire, id.valeur(), Optional.empty(), DEBUT, FIN);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.ventilation()
                .traiter(new CalculerIndicateurVentileRequete(sansInstallation, Optional.of("SPECIALITE"), Optional.empty())))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("installationId"));
    }

    @Test
    void doitRefuserDeVentilerUnIndicateurDExposition() {
        // Arrange
        IndicateurId id = creer(new SaisieFormuleVue(Optional.of(montage.programme), Set.of(), Optional.of("EXPOSITION"),
                Optional.of(montage.ventilateur), Optional.of(1000)));

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "SPECIALITE", Optional.empty())))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.DENOMINATEUR);
    }

    @Test
    void doitExigerLExercicePourLAxePeriodeFinanciere() {
        // Arrange
        IndicateurId id = creer(montage.formule());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "PERIODE_FINANCIERE", Optional.empty())))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("exerciceId"));
    }

    @Test
    void doitRefuserUnExerciceInconnu() {
        // Arrange
        IndicateurId id = creer(montage.formule());

        // Act & Assert
        assertThatExceptionOfType(ExerciceIntrouvable.class).isThrownBy(() -> montage.ventilation()
                .traiter(requete(id, "PERIODE_FINANCIERE", Optional.of(UUID.randomUUID()))));
    }

    @Test
    void doitRendreVideUnIndicateurDUnAutreTenant() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        CalculerIndicateurRequete autre = new CalculerIndicateurRequete(new LocataireId(UUID.randomUUID()), id.valeur(),
                Optional.of(montage.hull), DEBUT, FIN);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(new CalculerIndicateurVentileRequete(autre,
                Optional.of("SPECIALITE"), Optional.empty()));

        // Assert
        assertThat(resultat).isEmpty();
    }

    private IndicateurId creer(SaisieFormuleVue formule) {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("taux-1000"), Map.of("fr-CA", "Taux"), formule), CONSEILLERE));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id, String axe, Optional<UUID> exercice) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(montage.hull),
                DEBUT, FIN), Optional.of(axe), exercice);
    }

    private UUID cas(LocalDate debut) {
        UUID cas = UUID.randomUUID();
        montage.voisins.cas(new CasListeVue(cas, UUID.randomUUID(), Optional.of(montage.hull), debut, Optional.of(montage.confirme)));
        return cas;
    }

    /** Autant de cas confirmés qu'indiqué, au même séjour, portant cette valeur de l'axe. */
    private void casAuSejour(LocalDate debut, AxeSejourVue axe, ValeurAxeVue valeur, int nombre) {
        UUID sejour = UUID.randomUUID();
        montage.sejours.valeur(axe, sejour, valeur);
        for (int rang = 0; rang < nombre; rang++) {
            montage.voisins.sejourDuCas(cas(debut), sejour);
        }
    }
}
