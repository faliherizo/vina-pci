package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.VentilationParPeriodeVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.ExerciceIntrouvable;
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

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Taux ventilé croisé avec les périodes financières (ST-27) : CA-1 (colonnes par période), CA-2 (axe période refusé). */
class VentilationParPeriodeTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final ValeurAxeVue MEDECINE = new ValeurAxeVue("CLINIBASE|MED", "MED", Optional.empty(), Map.of());

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();

    @Test
    void doitVentilerLAxeSurLExerciceEtSurChaquePeriode() {
        // Arrange
        IndicateurId id = creer();
        ExerciceId exercice = exercice();
        UUID sejour = UUID.randomUUID();
        montage.sejours.valeur(AxeSejourVue.SPECIALITE, sejour, MEDECINE);
        montage.sejours.presence(AxeSejourVue.SPECIALITE, MEDECINE, 500);
        montage.voisins.sejourDuCas(cas(LocalDate.parse("2026-04-02")), sejour);
        montage.voisins.sejourDuCas(cas(LocalDate.parse("2026-05-01")), sejour);

        // Act
        Optional<VentilationParPeriodeVue> resultat = montage.ventilationParPeriode().traiter(requete(id, "SPECIALITE",
                Optional.of(exercice.valeur())));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.exercice().axe()).isEqualTo("SPECIALITE");
            assertThat(vue.exercice().lignes().getFirst().calcul().numerateur()).isEqualTo(2);
            assertThat(vue.exercice().global().debut()).isEqualTo(LocalDate.parse("2026-04-01"));
            assertThat(vue.periodes()).hasSize(13);
            assertThat(vue.periodes()).extracting(colonne -> colonne.periode().numero()).startsWith(1, 2, 3).endsWith(13);
            assertThat(vue.periodes()).extracting(colonne -> colonne.ventilation().global().calcul().numerateur())
                    .containsExactly(1L, 1L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L);
            assertThat(vue.periodes().getFirst().ventilation().global().fin()).isEqualTo(vue.periodes().getFirst().periode().fin());
        });
    }

    @Test
    void doitRefuserDeCroiserLaPeriodeFinanciereAvecElleMeme() {
        // Arrange
        IndicateurId id = creer();
        ExerciceId exercice = exercice();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> montage.ventilationParPeriode().traiter(requete(id, "PERIODE_FINANCIERE", Optional.of(exercice.valeur()))))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code)
                        .containsExactly("analytique.ventilation.croisement-identique"));
    }

    @Test
    void doitExigerUnExercice() {
        // Arrange
        IndicateurId id = creer();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> montage.ventilationParPeriode().traiter(requete(id, "SPECIALITE", Optional.empty())))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("exerciceId"));
    }

    @Test
    void doitRefuserUnExerciceInconnu() {
        // Arrange
        IndicateurId id = creer();

        // Act & Assert
        assertThatExceptionOfType(ExerciceIntrouvable.class).isThrownBy(() -> montage.ventilationParPeriode()
                .traiter(requete(id, "SPECIALITE", Optional.of(UUID.randomUUID()))));
    }

    @Test
    void doitRendreVideUnIndicateurInconnuDuTenant() {
        // Arrange
        ExerciceId exercice = exercice();
        CalculerIndicateurRequete inconnu = new CalculerIndicateurRequete(locataire, UUID.randomUUID(), Optional.of(montage.hull),
                Optional.empty(), Optional.empty());

        // Act
        Optional<VentilationParPeriodeVue> resultat = montage.ventilationParPeriode().traiter(new CalculerIndicateurVentileRequete(
                inconnu, Optional.of("SPECIALITE"), Optional.of(exercice.valeur())));

        // Assert
        assertThat(resultat).isEmpty();
    }

    private IndicateurId creer() {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("taux-1000"), Map.of("fr-CA", "Taux"), montage.formule()), CONSEILLERE));
    }

    private ExerciceId exercice() {
        return montage.definitionExercice().traiter(new DefinirExerciceCommande(locataire, Optional.of("2026-2027"),
                StrategieGenerationPeriodes.TREIZE_PERIODES.generer(LocalDate.parse("2026-04-01")).stream()
                        .map(bornes -> new DefinirExerciceCommande.PeriodeSaisie(Optional.of(bornes.debut()), Optional.of(bornes.fin())))
                        .toList()));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id, String axe, Optional<UUID> exercice) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(montage.hull),
                Optional.empty(), Optional.empty()), Optional.of(axe), exercice);
    }

    private UUID cas(LocalDate debut) {
        UUID cas = UUID.randomUUID();
        montage.voisins.cas(new CasListeVue(cas, UUID.randomUUID(), Optional.of(montage.hull), debut, Optional.of(montage.confirme)));
        return cas;
    }
}
