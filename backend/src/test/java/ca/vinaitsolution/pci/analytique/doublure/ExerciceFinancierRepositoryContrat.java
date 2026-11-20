package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du calendrier financier, exécuté contre la doublure et contre Spring Data JPA / PostgreSQL (LSP, ADR 0009). */
public interface ExerciceFinancierRepositoryContrat {

    ExerciceFinancierRepository exercices();

    private static ExerciceFinancier exercice(LocataireId locataire, String nom, LocalDate debut) {
        return new ExerciceFinancier(new ExerciceId(UUID.randomUUID()), locataire, new NomExercice(nom),
                StrategieGenerationPeriodes.TREIZE_PERIODES.generer(debut));
    }

    @Test
    default void doitRelireUnExerciceDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ExerciceFinancier exercice = exercice(locataire, "2026-2027", LocalDate.parse("2026-04-01"));
        exercices().enregistrer(exercice);

        // Act
        Optional<ExerciceFinancier> relu = exercices().charger(locataire, exercice.id());

        // Assert
        assertThat(relu).get().usingRecursiveComparison().isEqualTo(exercice);
        assertThat(exercices().parNom(locataire, new NomExercice("2026-2027"))).get().extracting(ExerciceFinancier::id)
                .isEqualTo(exercice.id());
        assertThat(exercices().charger(new LocataireId(UUID.randomUUID()), exercice.id())).isEmpty();
        assertThat(exercices().parNom(new LocataireId(UUID.randomUUID()), new NomExercice("2026-2027"))).isEmpty();
    }

    @Test
    default void doitRemplacerLesPeriodesDUnExerciceEnregistre() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        ExerciceFinancier exercice = exercice(locataire, "2026-2027", LocalDate.parse("2026-04-01"));
        exercices().enregistrer(exercice);
        exercice.redefinir(List.of(new BornesPeriode(LocalDate.parse("2026-04-01"), LocalDate.parse("2026-09-30")),
                new BornesPeriode(LocalDate.parse("2026-10-01"), LocalDate.parse("2027-03-31"))));

        // Act
        exercices().enregistrer(exercice);

        // Assert
        assertThat(exercices().charger(locataire, exercice.id())).get().extracting(relu -> relu.periodes().size()).isEqualTo(2);
    }

    @Test
    default void doitListerLesExercicesDuPlusRecentAuPlusAncien() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        exercices().enregistrer(exercice(locataire, "2025-2026", LocalDate.parse("2025-04-01")));
        exercices().enregistrer(exercice(locataire, "2026-2027", LocalDate.parse("2026-04-01")));
        exercices().enregistrer(exercice(new LocataireId(UUID.randomUUID()), "2024-2025", LocalDate.parse("2024-04-01")));

        // Act
        List<ExerciceFinancier> liste = exercices().lister(locataire);

        // Assert
        assertThat(liste).extracting(exercice -> exercice.nom().valeur()).containsExactly("2026-2027", "2025-2026");
    }
}
