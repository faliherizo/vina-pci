package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.application.requete.GenererPeriodesRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ListerExercicesRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.GenererPeriodesGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.ExerciceVue;
import ca.vinaitsolution.pci.analytique.application.vue.PeriodeFinanciereVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Calendrier financier du tenant (ST-16 b, règle 11) : enregistrement (CA-7), contiguïté (CA-8), proposition de périodes. */
class CalendrierFinancierTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final GenererPeriodesGestionnaire generation = new GenererPeriodesGestionnaire();

    @Test
    void doitEnregistrerUnExerciceEtLeLister() {
        // Act
        ExerciceId id = montage.definitionExercice().traiter(commande("2026-2027", periode("2026-04-01", "2026-09-30"),
                periode("2026-10-01", "2027-03-31")));

        // Assert
        assertThat(montage.listeExercices().traiter(new ListerExercicesRequete(locataire))).singleElement().satisfies(vue -> {
            assertThat(vue.id()).isEqualTo(id.valeur());
            assertThat(vue.nom()).isEqualTo("2026-2027");
            assertThat(vue.periodes()).containsExactly(new PeriodeFinanciereVue(1, LocalDate.parse("2026-04-01"), LocalDate.parse("2026-09-30")),
                    new PeriodeFinanciereVue(2, LocalDate.parse("2026-10-01"), LocalDate.parse("2027-03-31")));
        });
    }

    @Test
    void doitRemplacerLesPeriodesDUnExerciceDuMemeNom() {
        // Arrange
        ExerciceId id = montage.definitionExercice().traiter(commande("2026-2027", periode("2026-04-01", "2027-03-31")));

        // Act
        ExerciceId remplace = montage.definitionExercice().traiter(commande("2026-2027", periode("2026-04-01", "2026-09-30"),
                periode("2026-10-01", "2027-03-31")));

        // Assert
        assertThat(remplace).isEqualTo(id);
        assertThat(montage.listeExercices().traiter(new ListerExercicesRequete(locataire))).singleElement()
                .extracting(vue -> vue.periodes().size()).isEqualTo(2);
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({"2026-09-15, periodes[1].debut", "2026-10-02, periodes[1].debut"})
    void doitRefuserDesPeriodesQuiSeChevauchentOuLaissentUnTrou(LocalDate debutSeconde, String champ) {
        // Arrange
        DefinirExerciceCommande commande = commande("2026-2027", periode("2026-04-01", "2026-09-30"),
                new DefinirExerciceCommande.PeriodeSaisie(Optional.of(debutSeconde), Optional.of(LocalDate.parse("2027-03-31"))));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.definitionExercice().traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp(champ, "analytique.exercice.periodes-non-contigues")));
    }

    @Test
    void doitExigerLeDebutDeChaquePeriode() {
        // Arrange
        DefinirExerciceCommande commande = commande("2026-2027", new DefinirExerciceCommande.PeriodeSaisie(Optional.empty(),
                Optional.of(LocalDate.parse("2027-03-31"))));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.definitionExercice().traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("periodes[0].debut", "analytique.exercice.debut-requis")));
    }

    @Test
    void doitExigerLaFinDeChaquePeriode() {
        // Arrange
        DefinirExerciceCommande commande = commande("2026-2027", new DefinirExerciceCommande.PeriodeSaisie(
                Optional.of(LocalDate.parse("2026-04-01")), Optional.empty()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.definitionExercice().traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("periodes[0].fin", "analytique.exercice.fin-requise")));
    }

    @Test
    void doitExigerUnNom() {
        // Arrange
        DefinirExerciceCommande commande = new DefinirExerciceCommande(locataire, Optional.empty(), List.of(periode("2026-04-01",
                "2027-03-31")));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.definitionExercice().traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("nom"));
    }

    @ParameterizedTest(name = "{0} : {1} périodes jusqu'au {2}")
    @CsvSource({"TREIZE_PERIODES, 13, 2027-03-31", "MENSUELLE, 12, 2027-03-31"})
    void doitProposerLesPeriodesDUneStrategie(String strategie, int nombre, LocalDate fin) {
        // Act
        List<PeriodeFinanciereVue> periodes = generation.traiter(new GenererPeriodesRequete(Optional.of(strategie),
                Optional.of(LocalDate.parse("2026-04-01"))));

        // Assert
        assertThat(periodes).hasSize(nombre);
        assertThat(periodes.getFirst().debut()).isEqualTo(LocalDate.parse("2026-04-01"));
        assertThat(periodes.getLast()).extracting(PeriodeFinanciereVue::numero, PeriodeFinanciereVue::fin).containsExactly(nombre, fin);
    }

    @Test
    void doitRefuserUneStrategieInconnue() {
        // Arrange
        GenererPeriodesRequete requete = new GenererPeriodesRequete(Optional.of("TRIMESTRIELLE"), Optional.of(LocalDate.parse("2026-04-01")));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> generation.traiter(requete))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("strategie"));
    }

    @Test
    void doitExigerLePremierJourDeLaProposition() {
        // Arrange
        GenererPeriodesRequete requete = new GenererPeriodesRequete(Optional.of("MENSUELLE"), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> generation.traiter(requete))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ).containsExactly("debut"));
    }

    @Test
    void doitIsolerLeCalendrierDUnTenant() {
        // Arrange
        montage.definitionExercice().traiter(commande("2026-2027", periode("2026-04-01", "2027-03-31")));

        // Act
        List<ExerciceVue> exercices = montage.listeExercices().traiter(new ListerExercicesRequete(new LocataireId(UUID.randomUUID())));

        // Assert
        assertThat(exercices).isEmpty();
    }

    private DefinirExerciceCommande commande(String nom, DefinirExerciceCommande.PeriodeSaisie... periodes) {
        return new DefinirExerciceCommande(locataire, Optional.of(nom), List.of(periodes));
    }

    private static DefinirExerciceCommande.PeriodeSaisie periode(String debut, String fin) {
        return new DefinirExerciceCommande.PeriodeSaisie(Optional.of(LocalDate.parse(debut)), Optional.of(LocalDate.parse(fin)));
    }
}
