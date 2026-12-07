package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.AUJOURDHUI;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.DEBUT;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.planification;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat des ports {@link RendezVousRepository} et {@link RendezVousLecture} (ST-51, R-5) : un rendez-vous se retrouve par sa
 * référence dans son seul tenant, garde sa version et son signalement ; les porteurs attendus sont les rendez-vous prévus dont la
 * version courante est signalée, à partir du jour donné, par début, dans les installations demandées. Exécuté contre la doublure
 * en mémoire et contre Spring Data JPA sur PostgreSQL (LSP).
 */
public interface RendezVousRepositoryContrat {

    RendezVousRepository rendezVous();

    RendezVousLecture lecture();

    private static RendezVous signale(LocataireId locataire, Planification planification) {
        RendezVous attendu = RendezVousFabrique.rendezVous(locataire, new PatientRef(UUID.randomUUID()), planification);
        attendu.signaler(AUJOURDHUI);
        return attendu;
    }

    private Page<RendezVousAttenduVue> attendus(LocataireId locataire, Optional<Set<UUID>> installations) {
        return lecture().attendus(locataire, new CriteresRendezVousAttendus(AUJOURDHUI, installations, new Pagination(1, 20)));
    }

    @Test
    default void doitRetrouverUnRendezVousParSaReferenceDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        RendezVous ajoute = RendezVousFabrique.rendezVous(locataire, new PatientRef(UUID.randomUUID()), planification(DEBUT));
        rendezVous().ajouter(ajoute);

        // Act
        Optional<RendezVous> retrouve = rendezVous().parReference(locataire, ajoute.origine().reference());

        // Assert
        assertThat(retrouve).hasValueSatisfying(connu -> {
            assertThat(connu.id()).isEqualTo(ajoute.id());
            assertThat(connu.origine()).isEqualTo(ajoute.origine());
            assertThat(connu.etat()).isEqualTo(ajoute.etat());
        });
        assertThat(rendezVous().parReference(new LocataireId(UUID.randomUUID()), ajoute.origine().reference())).isEmpty();
    }

    @Test
    default void doitConserverLaNouvelleVersionEtSonSignalement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        PatientRef patient = new PatientRef(UUID.randomUUID());
        RendezVous modifie = RendezVousFabrique.rendezVous(locataire, patient, new Planification(DEBUT, RendezVousFabrique.HULL, Optional.empty()));
        rendezVous().ajouter(modifie);
        modifie.planifier(patient, planification(DEBUT.plusDays(1)));
        modifie.signaler(AUJOURDHUI);

        // Act
        rendezVous().mettreAJour(modifie);

        // Assert
        assertThat(rendezVous().parReference(locataire, modifie.origine().reference()))
                .hasValueSatisfying(connu -> assertThat(connu.etat()).isEqualTo(modifie.etat()));
    }

    @Test
    default void doitListerLesPorteursAttendusParDebut() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        RendezVous tardif = signale(locataire, planification(DEBUT.plusDays(3)));
        RendezVous premier = signale(locataire, planification(AUJOURDHUI.atStartOfDay()));
        rendezVous().ajouter(tardif);
        rendezVous().ajouter(premier);
        rendezVous().ajouter(RendezVousFabrique.rendezVous(locataire, new PatientRef(UUID.randomUUID()), planification(DEBUT)));
        rendezVous().ajouter(signale(new LocataireId(UUID.randomUUID()), planification(DEBUT)));

        // Act
        Page<RendezVousAttenduVue> page = attendus(locataire, Optional.empty());

        // Assert
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).containsExactly(
                new RendezVousAttenduVue(premier.id().valeur(), premier.origine().patient().valeur(), RendezVousFabrique.HULL.valeur(),
                        AUJOURDHUI.atStartOfDay(), Optional.of("CLIN-ORTHO")),
                new RendezVousAttenduVue(tardif.id().valeur(), tardif.origine().patient().valeur(), RendezVousFabrique.HULL.valeur(),
                        DEBUT.plusDays(3), Optional.of("CLIN-ORTHO")));
    }

    @Test
    default void doitExclureLesRendezVousPassesAnnulesOuModifiesDepuisLeSignalement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        RendezVous passe = signale(locataire, planification(DEBUT));
        rendezVous().ajouter(passe);
        RendezVous annule = signale(locataire, planification(DEBUT));
        annule.annuler(annule.origine().patient());
        rendezVous().ajouter(annule);
        RendezVous deplace = signale(locataire, planification(DEBUT));
        deplace.planifier(deplace.origine().patient(), planification(DEBUT.plusDays(1)));
        rendezVous().ajouter(deplace);

        // Act
        Page<RendezVousAttenduVue> page = lecture().attendus(locataire, new CriteresRendezVousAttendus(DEBUT.toLocalDate().plusDays(1),
                Optional.empty(), new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).isEmpty();
        assertThat(page.total()).isZero();
    }

    @Test
    default void doitLimiterLesPorteursAttendusAuxInstallationsDemandeesEtPaginer() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        InstallationRef gatineau = new InstallationRef(UUID.randomUUID());
        rendezVous().ajouter(signale(locataire, new Planification(DEBUT, gatineau, Optional.empty())));
        rendezVous().ajouter(signale(locataire, planification(DEBUT.plusHours(1))));
        rendezVous().ajouter(signale(locataire, new Planification(DEBUT.plusHours(2), gatineau, Optional.empty())));

        // Act
        Page<RendezVousAttenduVue> deuxieme = lecture().attendus(locataire, new CriteresRendezVousAttendus(AUJOURDHUI,
                Optional.of(Set.of(gatineau.valeur())), new Pagination(2, 1)));

        // Assert
        assertThat(deuxieme.total()).isEqualTo(2);
        assertThat(deuxieme.elements()).extracting(RendezVousAttenduVue::debut).containsExactly(DEBUT.plusHours(2));
        assertThat(deuxieme.elements()).extracting(RendezVousAttenduVue::clinique).containsExactly(Optional.empty());
        assertThat(attendus(locataire, Optional.of(Set.of())).total()).isZero();
    }
}
