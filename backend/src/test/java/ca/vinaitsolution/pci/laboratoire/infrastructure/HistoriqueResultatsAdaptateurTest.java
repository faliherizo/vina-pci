package ca.vinaitsolution.pci.laboratoire.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.HistoriqueResultats;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.Resultat;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ResultatRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.StatutResultat;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.VersionResultat;
import ca.vinaitsolution.pci.laboratoire.doublure.LaboratoireFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Organismes publiés des résultats (ST-24) contre PostgreSQL réel : version courante, tenant seulement. */
class HistoriqueResultatsAdaptateurTest extends IntegrationPostgres {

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

    @Test
    void doitRendreLaVersionCouranteDesResultatsPrelevesDansLaFenetre() {
        // Arrange
        PatientRef patient = new PatientRef(UUID.randomUUID());
        Resultat resultat = LaboratoireFabrique.resultat(locataire, patient, "R-" + UUID.randomUUID());
        resultats.ajouter(resultat);
        SejourRef sejour = new SejourRef(UUID.randomUUID());
        ValeurRef autre = new ValeurRef(UUID.randomUUID());
        resultat.reviser(patient, revision(Optional.of(sejour), LaboratoireFabrique.PRELEVEMENT, autre));
        resultats.mettreAJour(resultat);

        // Act
        List<ResultatHistoriqueVue> vues = historique.prelevesEntre(locataire, LaboratoireFabrique.PRELEVEMENT,
                LaboratoireFabrique.PRELEVEMENT.plusHours(1), 10);

        // Assert
        assertThat(vues).containsExactly(new ResultatHistoriqueVue(resultat.id().valeur(), patient.valeur(), Optional.of(sejour.valeur()),
                LaboratoireFabrique.HEMOCULTURE.valeur(), List.of(autre.valeur()), LaboratoireFabrique.PRELEVEMENT));
    }

    @Test
    void doitEcarterLesResultatsDontLaVersionCouranteSortDeLaFenetre() {
        // Arrange
        PatientRef patient = new PatientRef(UUID.randomUUID());
        Resultat avance = LaboratoireFabrique.resultat(locataire, patient, "R-" + UUID.randomUUID());
        Resultat recule = LaboratoireFabrique.resultat(locataire, patient, "R-" + UUID.randomUUID());
        resultats.ajouter(avance);
        resultats.ajouter(recule);
        avance.reviser(patient, revision(Optional.empty(), LaboratoireFabrique.PRELEVEMENT.minusMinutes(1), LaboratoireFabrique.SARM));
        recule.reviser(patient, revision(Optional.empty(), LaboratoireFabrique.PRELEVEMENT.plusHours(1), LaboratoireFabrique.SARM));
        resultats.mettreAJour(avance);
        resultats.mettreAJour(recule);

        // Act
        List<ResultatHistoriqueVue> vues = historique.prelevesEntre(locataire, LaboratoireFabrique.PRELEVEMENT,
                LaboratoireFabrique.PRELEVEMENT.plusHours(1), 10);

        // Assert
        assertThat(vues).isEmpty();
    }

    private static VersionResultat revision(Optional<SejourRef> sejour, LocalDateTime preleveLe, ValeurRef organisme) {
        return new VersionResultat(StatutResultat.FINAL, sejour, new VersionResultat.Constats(LaboratoireFabrique.HEMOCULTURE, preleveLe,
                List.of(organisme)), LaboratoireFabrique.RECEPTION.plusSeconds(60));
    }
}
