package ca.vinaitsolution.pci.parcours.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.requete.ListerRendezVousAttendusRequete;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerRendezVousAttendusGestionnaire;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.doublure.RendezVousMemoire;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.AUJOURDHUI;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.DEBUT;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.HULL;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.planification;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.rendezVous;
import static org.assertj.core.api.Assertions.assertThat;

/** Porteurs attendus (ST-51, CA-8) : à partir du jour de l'horloge, dans les installations où la personne lit le parcours (MT-07). */
class ListerRendezVousAttendusGestionnaireTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final RendezVousMemoire memoire = new RendezVousMemoire();
    private final InstallationRef gatineau = new InstallationRef(UUID.randomUUID());

    private void attendu(Planification planification) {
        RendezVous signale = rendezVous(locataire, new PatientRef(UUID.randomUUID()), planification);
        signale.signaler(AUJOURDHUI.minusDays(30));
        memoire.ajouter(signale);
    }

    private ListerRendezVousAttendusGestionnaire liste(Optional<Set<UUID>> portee) {
        return new ListerRendezVousAttendusGestionnaire(memoire, permission -> permission.equals("parcours.lire") ? portee : Optional.of(Set.of()),
                new HorlogeFixePatient(Instant.parse(AUJOURDHUI + "T13:00:00Z")));
    }

    @Test
    void doitListerLesAttendusDesInstallationsDeLaPorteeAPartirDAujourdhui() {
        // Arrange
        attendu(planification(DEBUT));
        attendu(new Planification(DEBUT, gatineau, Optional.empty()));
        attendu(planification(AUJOURDHUI.minusDays(1).atTime(9, 0)));

        // Act
        Page<RendezVousAttenduVue> page = liste(Optional.of(Set.of(HULL.valeur())))
                .traiter(new ListerRendezVousAttendusRequete(locataire, new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).extracting(RendezVousAttenduVue::installationId).containsExactly(HULL.valeur());
    }

    @Test
    void doitListerToutLeTenantPourUnePorteeGlobale() {
        // Arrange
        attendu(planification(DEBUT));
        attendu(new Planification(DEBUT.plusHours(1), gatineau, Optional.empty()));

        // Act
        Page<RendezVousAttenduVue> page = liste(Optional.empty()).traiter(new ListerRendezVousAttendusRequete(locataire, new Pagination(1, 20)));

        // Assert
        assertThat(page.total()).isEqualTo(2);
    }
}
