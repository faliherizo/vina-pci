package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.OccupationUnitesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat de l'occupation des unités contre l'adaptateur JPA et PostgreSQL réel, sous RLS (ST-36 b, ADR 0039). */
class OccupationUnitesAdaptateurTest extends IntegrationPostgres implements OccupationUnitesContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private OccupationUnites occupation;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public OccupationUnites occupation() {
        return occupation;
    }

    @Test
    void doitDecouperLesSejoursDemandesParLots() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour sejour = sejour(locataire, HULL, URGENCE, "2026-03-10T09:00");
        Set<SejourJourVue> demandes = new HashSet<>();
        IntStream.range(0, 1_500).forEach(rang -> demandes.add(new SejourJourVue(UUID.randomUUID(), LocalDate.parse("2026-03-11"))));
        SejourJourVue connue = new SejourJourVue(sejour.id().valeur(), LocalDate.parse("2026-03-11"));
        demandes.add(connue);

        // Act
        Map<SejourJourVue, UUID> unites = occupation.unites(locataire, demandes);

        // Assert
        assertThat(unites).containsExactly(Map.entry(connue, URGENCE.valeur()));
    }

    @Test
    void doitLireLesSejoursPresentsParPagesSansEnPerdreAuPassage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        IntStream.range(0, 1_001).forEach(rang -> sejour(locataire, HULL, URGENCE, "2026-03-30T09:00"));

        // Act
        List<PresenceUniteVue> presences = occupation.patientsJours(locataire, MARS);

        // Assert
        assertThat(presences).containsExactly(new PresenceUniteVue(URGENCE.valeur(), 2_002));
    }
}
