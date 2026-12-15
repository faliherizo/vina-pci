package ca.vinaitsolution.pci.laboratoire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.Resultat;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.laboratoire.doublure.LaboratoireFabrique;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Organismes publiés des résultats (ST-24) sur SQL Server (ST-70 d) : version courante, tenant seulement. */
class HistoriqueResultatsSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private ResultatRepository resultats;

    @Autowired
    private HistoriqueResultats historique;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Test
    void doitRendreLesOrganismesDesResultatsDuTenant() {
        // Arrange
        Resultat resultat = LaboratoireFabrique.resultat(locataire, new PatientRef(UUID.randomUUID()), "R-" + UUID.randomUUID());
        resultats.ajouter(resultat);
        UUID inconnu = UUID.randomUUID();

        // Act
        Map<UUID, List<UUID>> organismes = historique.organismes(locataire, Set.of(resultat.id().valeur(), inconnu));

        // Assert
        assertThat(organismes).containsExactly(Map.entry(resultat.id().valeur(), List.of(LaboratoireFabrique.SARM.valeur())));
        assertThat(historique.organismes(new LocataireId(UUID.randomUUID()), Set.of(resultat.id().valeur()))).isEmpty();
    }

    @Test
    void doitNeRienLireSansResultatDemande() {
        // Act
        Map<UUID, List<UUID>> organismes = historique.organismes(locataire, Set.of());

        // Assert
        assertThat(organismes).isEmpty();
    }
}
