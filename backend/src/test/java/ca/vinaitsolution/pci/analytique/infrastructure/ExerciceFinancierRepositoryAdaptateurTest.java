package ca.vinaitsolution.pci.analytique.infrastructure;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.exception.NomExerciceDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.analytique.doublure.ExerciceFinancierRepositoryContrat;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat du calendrier financier contre Spring Data JPA et PostgreSQL réel (ADR 0009) : RLS forcée, périodes en JSONB. */
class ExerciceFinancierRepositoryAdaptateurTest extends IntegrationPostgres implements ExerciceFinancierRepositoryContrat {

    @Autowired
    private ExerciceFinancierRepository exercices;

    @Override
    public ExerciceFinancierRepository exercices() {
        return exercices;
    }

    /** Deux créations simultanées du même nom : l'unicité en base répond 409, pas 500. */
    @Test
    void doitRefuserUnSecondExerciceDuMemeNom() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        exercices.enregistrer(exercice(locataire));
        ExerciceFinancier concurrent = exercice(locataire);

        // Act & Assert
        assertThatExceptionOfType(NomExerciceDejaUtilise.class).isThrownBy(() -> exercices.enregistrer(concurrent));
    }

    private static ExerciceFinancier exercice(LocataireId locataire) {
        return new ExerciceFinancier(new ExerciceId(UUID.randomUUID()), locataire, new NomExercice("2026-2027"),
                StrategieGenerationPeriodes.MENSUELLE.generer(LocalDate.parse("2026-04-01")));
    }
}
