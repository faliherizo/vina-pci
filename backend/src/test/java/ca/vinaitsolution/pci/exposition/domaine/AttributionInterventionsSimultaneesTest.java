package ca.vinaitsolution.pci.exposition.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.service.AttributionIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Deux interventions commencées au même instant : l'attribution départage par identifiant, de façon stable. */
class AttributionInterventionsSimultaneesTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final PatientRef PATIENT = new PatientRef(UUID.randomUUID());
    private static final LocalDateTime DEBUT = LocalDateTime.parse("2026-03-10T08:00");

    private static Exposition intervention(String identifiant) {
        return Exposition.declarer(new Exposition.Identite(new ExpositionId(UUID.fromString(identifiant)), LOCATAIRE),
                new Exposition.Declaration(PATIENT, ExpositionFabrique.INTERVENTION, ExpositionFabrique.HULL, DEBUT,
                        new Exposition.Origine(Provenance.SAISIE, ExpositionFabrique.CONSEILLERE)));
    }

    @Test
    void doitRetenirLePlusGrandIdentifiantEntreDeuxInterventionsSimultanees() {
        // Arrange
        Exposition premiere = intervention("00000000-0000-4000-8000-000000000001");
        Exposition seconde = intervention("00000000-0000-4000-8000-000000000002");

        // Act
        Optional<Exposition> attribuee = AttributionIntervention.attribuee(List.of(premiere, seconde), PATIENT, ExpositionFabrique.HULL,
                LocalDate.parse("2026-03-12"));

        // Assert
        assertThat(attribuee).get().extracting(Exposition::id).isEqualTo(seconde.id());
    }
}
