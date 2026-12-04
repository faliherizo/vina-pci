package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.VentilationParPeriodeVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Taux ventilé par mission de l'installation (ST-36, R-1 à R-6) : type d'installation désigné, portée, taux poolé. */
class VentilationMissionAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final UUID pontiac = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private UUID ch;
    private UUID chsld;

    @BeforeEach
    void fixerLesInstallationsEtLeursMissions() {
        ch = montage.missions.mission("CH", "Centre hospitalier", "Hospital centre");
        chsld = montage.missions.mission("CHSLD", "Centre d'hébergement", "Long-term care centre");
        montage.missions.installation(montage.hull, Optional.of(ch));
        montage.missions.installation(pontiac, Optional.of(ch));
        montage.missions.installation(gatineau, Optional.of(chsld));
        montage.voisins.patientsJours(montage.hull, 1000);
        montage.voisins.patientsJours(pontiac, 1000);
        montage.voisins.patientsJours(gatineau, 500);
    }

    @Test
    void doitRegrouperLesInstallationsParMissionEtPoolerLeTaux() {
        // Arrange
        IndicateurId id = creer();
        cas(montage.hull, 2);
        cas(pontiac, 1);
        cas(gatineau, 1);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, Optional.empty()));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("MISSION");
            assertThat(vue.nonAttribues()).isZero();
            assertThat(vue.global().installationId()).isEmpty();
            assertThat(vue.global().debut()).isEqualTo(DEBUT.orElseThrow());
            assertThat(vue.global().fin()).isEqualTo(FIN.orElseThrow());
            assertThat(vue.global().calcul()).isEqualTo(new ResultatIndicateurVue.Calcul(4, 2500, Optional.of(new BigDecimal("1.60"))));
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle(), LigneVentileeVue::calcul).containsExactlyInAnyOrder(
                    tuple(ch.toString(), new ResultatIndicateurVue.Calcul(3, 2000, Optional.of(new BigDecimal("1.50")))),
                    tuple(chsld.toString(), new ResultatIndicateurVue.Calcul(1, 500, Optional.of(new BigDecimal("2.00")))));
        });
        assertThat(montage.missions.jours()).containsExactly(FIN.orElseThrow());
    }

    @Test
    void doitNommerLaMissionParLeCatalogueDuTenant() {
        // Arrange
        IndicateurId id = creer();

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, Optional.of(gatineau)));

        // Assert
        assertThat(resultat).get().extracting(ResultatVentileVue::lignes).satisfies(lignes -> assertThat(lignes)
                .extracting(ligne -> ligne.valeur().code(), ligne -> ligne.valeur().nom(), ligne -> ligne.valeur().libelles(),
                        ligne -> ligne.valeur().periode())
                .containsExactly(tuple("CHSLD", Optional.empty(), Map.of("fr-CA", "Centre d'hébergement", "en-CA", "Long-term care centre"),
                        Optional.empty())));
    }

    @Test
    void doitNeRetenirQueLesInstallationsDeLaPortee() {
        // Arrange
        IndicateurId id = creer();
        cas(montage.hull, 2);
        cas(gatineau, 1);
        montage.portee.lecture(Set.of(montage.hull));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, Optional.empty()));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.global().calcul().numerateur()).isEqualTo(2);
            assertThat(vue.global().calcul().denominateur()).isEqualTo(1000);
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle()).containsExactly(ch.toString());
        });
    }

    @Test
    void doitSeLimiterALInstallationDemandee() {
        // Arrange
        IndicateurId id = creer();
        cas(montage.hull, 2);
        cas(gatineau, 1);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, Optional.of(gatineau)));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.global().installationId()).contains(gatineau);
            assertThat(vue.global().calcul()).isEqualTo(new ResultatIndicateurVue.Calcul(1, 500, Optional.of(new BigDecimal("2.00"))));
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle()).containsExactly(chsld.toString());
        });
    }

    @Test
    void doitRefuserUneInstallationHorsPortee() {
        // Arrange
        IndicateurId id = creer();
        montage.portee.lecture(Set.of(montage.hull));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, Optional.of(gatineau))));
    }

    @Test
    void doitCompterNonAttribuesLesCasDUneInstallationSansMission() {
        // Arrange
        IndicateurId id = creer();
        UUID sansType = UUID.randomUUID();
        UUID typeRetire = UUID.randomUUID();
        montage.missions.installation(sansType, Optional.empty());
        montage.missions.installation(typeRetire, Optional.of(UUID.randomUUID()));
        montage.voisins.patientsJours(sansType, 300);
        montage.voisins.patientsJours(typeRetire, 200);
        cas(montage.hull, 1);
        cas(sansType, 2);
        cas(typeRetire, 1);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, Optional.empty()));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.nonAttribues()).isEqualTo(3);
            assertThat(vue.global().calcul().numerateur()).isEqualTo(4);
            assertThat(vue.global().calcul().denominateur()).isEqualTo(3000);
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle(), ligne -> ligne.calcul().numerateur())
                    .containsExactlyInAnyOrder(tuple(ch.toString(), 1L), tuple(chsld.toString(), 0L));
        });
    }

    @Test
    void doitRefuserUneListeDInstallationsQuiAtteintLaBorneDuReferentiel() {
        // Arrange
        IndicateurId id = creer();
        IntStream.range(3, ReferentielBorne.MAXIMUM).forEach(rang -> montage.missions.installation(UUID.randomUUID(), Optional.of(ch)));

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class).isThrownBy(() -> montage.ventilation().traiter(requete(id, Optional.empty())))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.TROP_D_INSTALLATIONS);
    }

    @Test
    void doitRefuserSansAucuneInstallationRetenue() {
        // Arrange
        IndicateurId id = creer();
        montage.portee.lecture(Set.of());

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, Optional.empty())));
    }

    @Test
    void doitRendreVideUnIndicateurInconnu() {
        // Arrange
        CalculerIndicateurVentileRequete inconnu = new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire,
                UUID.randomUUID(), Optional.empty(), DEBUT, FIN), Optional.of("MISSION"), Optional.empty());

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(inconnu);

        // Assert
        assertThat(resultat).isEmpty();
    }

    @Test
    void doitValiderLaPeriode() {
        // Arrange
        IndicateurId id = creer();
        CalculerIndicateurVentileRequete sansFin = new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire,
                id.valeur(), Optional.empty(), DEBUT, Optional.empty()), Optional.of("MISSION"), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.ventilation().traiter(sansFin))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("fin"));
    }

    @Test
    void doitSeCroiserAvecLesPeriodesFinancieres() {
        // Arrange
        IndicateurId id = creer();
        ExerciceId exercice = montage.definitionExercice().traiter(new DefinirExerciceCommande(locataire, Optional.of("2026-2027"),
                StrategieGenerationPeriodes.TREIZE_PERIODES.generer(LocalDate.parse("2026-04-01")).stream()
                        .map(bornes -> new DefinirExerciceCommande.PeriodeSaisie(Optional.of(bornes.debut()), Optional.of(bornes.fin())))
                        .toList()));
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), UUID.randomUUID(), Optional.of(gatineau), LocalDate.parse("2026-04-02"),
                Optional.of(montage.confirme)));

        // Act
        Optional<VentilationParPeriodeVue> resultat = montage.ventilationParPeriode().traiter(new CalculerIndicateurVentileRequete(
                new CalculerIndicateurRequete(locataire, id.valeur(), Optional.empty(), Optional.empty(), Optional.empty()),
                Optional.of("MISSION"), Optional.of(exercice.valeur())));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.exercice().axe()).isEqualTo("MISSION");
            assertThat(vue.exercice().global().calcul().numerateur()).isEqualTo(1);
            assertThat(vue.periodes()).hasSize(13);
            assertThat(vue.periodes().getFirst().ventilation().lignes()).extracting(ligne -> ligne.valeur().cle(),
                    ligne -> ligne.calcul().numerateur()).containsExactlyInAnyOrder(tuple(ch.toString(), 0L), tuple(chsld.toString(), 1L));
        });
    }

    private IndicateurId creer() {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("bac-1000"), Map.of("fr-CA", "Bactériémies"), montage.formule()), CONSEILLERE));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id, Optional<UUID> installation) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), installation, DEBUT, FIN),
                Optional.of("MISSION"), Optional.empty());
    }

    /** Cas confirmés de l'installation, débutés dans la période. */
    private void cas(UUID installation, int nombre) {
        for (int rang = 0; rang < nombre; rang++) {
            montage.voisins.cas(new CasListeVue(UUID.randomUUID(), UUID.randomUUID(), Optional.of(installation),
                    LocalDate.parse("2026-03-10"), Optional.of(montage.confirme)));
        }
    }
}
