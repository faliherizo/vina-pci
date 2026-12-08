package ca.vinaitsolution.pci.parcours.application;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.commande.RecevoirRendezVousCommande;
import ca.vinaitsolution.pci.parcours.application.commande.gestionnaire.RecevoirRendezVousGestionnaire;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import ca.vinaitsolution.pci.parcours.domaine.evenement.PorteurAttenduSignale;
import ca.vinaitsolution.pci.parcours.domaine.exception.RendezVousAutrePatient;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.doublure.RendezVousMemoire;
import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.AUJOURDHUI;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.DEBUT;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.HULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Réception d'un rendez-vous par le module parcours (ST-51, CA-3 à CA-5) : création, nouvelle version, annulation ; signalement
 * du porteur attendu publié au plus une fois par version, seulement pour un rendez-vous prévu et à venir, si l'appelant le demande.
 */
class RecevoirRendezVousGestionnaireTest {

    private static final UUID ID = UUID.fromString("00000000-0000-4000-8000-0000000005d1");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final RendezVousMemoire memoire = new RendezVousMemoire();
    private final List<EvenementDomaine> publies = new ArrayList<>();
    private final EquivalencesPatientsFixes equivalences = new EquivalencesPatientsFixes();
    private final RecevoirRendezVousGestionnaire reception = new RecevoirRendezVousGestionnaire(memoire, equivalences, () -> ID,
            new RecevoirRendezVousGestionnaire.Signalement(new HorlogeFixePatient(Instant.parse(AUJOURDHUI + "T13:00:00Z")), publies::add));

    private RendezVousRecuVue recu(LocalDateTime debut, boolean estAnnule, boolean estASignaler) {
        return new RendezVousRecuVue(patient, HULL.valeur(), new RendezVousRecuVue.Source("ERDV", "RDV-77"), debut,
                Optional.of("CLIN-ORTHO"), estAnnule, estASignaler);
    }

    private boolean recevoir(RendezVousRecuVue recu) {
        return reception.traiter(new RecevoirRendezVousCommande(locataire, recu));
    }

    private List<RendezVousAttenduVue> attendus() {
        return memoire.attendus(locataire, new CriteresRendezVousAttendus(AUJOURDHUI, Optional.empty(), new Pagination(1, 20))).elements();
    }

    @Test
    void doitCreerEtSignalerLeRendezVousAVenirDUnPorteur() {
        // Act
        boolean estModifie = recevoir(recu(DEBUT, false, true));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(publies).containsExactly(new PorteurAttenduSignale(locataire, ID));
        assertThat(attendus()).extracting(RendezVousAttenduVue::id).containsExactly(ID);
    }

    @Test
    void doitCreerSansSignalerLeRendezVousDUnUsagerSansStatut() {
        // Act
        boolean estModifie = recevoir(recu(DEBUT, false, false));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(publies).isEmpty();
        assertThat(attendus()).isEmpty();
    }

    @Test
    void doitNeRienSignalerDeNouveauPourUneVersionDejaSignalee() {
        // Arrange
        recevoir(recu(DEBUT, false, true));

        // Act
        boolean estModifie = recevoir(recu(DEBUT, false, true));

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(publies).hasSize(1);
    }

    @Test
    void doitSignalerLaNouvelleVersionDUnRendezVousDeplace() {
        // Arrange
        recevoir(recu(DEBUT, false, true));

        // Act
        boolean estModifie = recevoir(recu(DEBUT.plusDays(2), false, true));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(publies).hasSize(2);
        assertThat(attendus()).extracting(RendezVousAttenduVue::debut).containsExactly(DEBUT.plusDays(2));
    }

    @Test
    void doitRetirerDesAttendusUnRendezVousDeplacePourUnPatientSansStatut() {
        // Arrange
        recevoir(recu(DEBUT, false, true));

        // Act
        recevoir(recu(DEBUT.plusDays(2), false, false));

        // Assert
        assertThat(publies).hasSize(1);
        assertThat(attendus()).isEmpty();
    }

    @Test
    void doitIgnorerLAnnulationDUnRendezVousInconnu() {
        // Act
        boolean estModifie = recevoir(recu(DEBUT, true, false));

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(memoire.parReference(locataire, new ReferenceRendezVous("ERDV", "RDV-77"))).isEmpty();
    }

    @Test
    void doitAnnulerSansSignalerLeRendezVousConnu() {
        // Arrange
        recevoir(recu(DEBUT, false, true));

        // Act
        boolean estAnnule = recevoir(recu(DEBUT, true, false));

        // Assert
        assertThat(estAnnule).isTrue();
        assertThat(attendus()).isEmpty();
        assertThat(publies).hasSize(1);
    }

    @Test
    void doitLaisserLeSurvivantDUneFusionAnnulerLeRendezVousDuDossierAbsorbe() {
        // Arrange
        recevoir(recu(DEBUT, false, true));
        UUID survivant = UUID.randomUUID();
        equivalences.fusionner(locataire, survivant.toString(), patient.toString());

        // Act
        boolean estAnnule = recevoir(new RendezVousRecuVue(survivant, HULL.valeur(), new RendezVousRecuVue.Source("ERDV", "RDV-77"), DEBUT,
                Optional.of("CLIN-ORTHO"), true, false));

        // Assert
        assertThat(estAnnule).isTrue();
        assertThat(attendus()).isEmpty();
    }

    @Test
    void doitRefuserLeRendezVousConnuRecuPourUnPatientSansLien() {
        // Arrange
        recevoir(recu(DEBUT, false, true));
        RendezVousRecuVue autre = new RendezVousRecuVue(UUID.randomUUID(), HULL.valeur(), new RendezVousRecuVue.Source("ERDV", "RDV-77"),
                DEBUT, Optional.of("CLIN-ORTHO"), true, false);

        // Act & Assert
        assertThatExceptionOfType(RendezVousAutrePatient.class).isThrownBy(() -> recevoir(autre));
    }

    @Test
    void doitNePasSignalerUnRendezVousPasse() {
        // Act
        boolean estModifie = recevoir(recu(AUJOURDHUI.minusDays(1).atTime(10, 0), false, true));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(publies).isEmpty();
    }
}
