package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.RecevoirMessageCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.JournalMessagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RapprochementPatientGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RecevoirMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementAdtGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementDecesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementFusionGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementOruGestionnaire;
import ca.vinaitsolution.pci.integration.application.port.UniteDeTravail;
import ca.vinaitsolution.pci.integration.application.vue.ReceptionVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.CodeConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ConnecteurId;
import ca.vinaitsolution.pci.integration.domaine.valeur.DefinitionConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.NomConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ParametresConnecteur;
import ca.vinaitsolution.pci.integration.doublure.ActivitesFabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionMemoire;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Réception des rendez-vous eRDV {@code SIU} (ST-51, CA-1 à CA-6) : patient rapproché sans inscription, installation du connecteur
 * ou de l'établissement AIL-3.4, statut de porteur ou de précautions du jour de réception, remise au module parcours.
 */
class RecevoirRendezVousTest {

    private static final String SOURCE = "ERDV";
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID installation = UUID.randomUUID();
    private final UUID patient = UUID.randomUUID();
    private final IntegrationMemoire memoire = new IntegrationMemoire();
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final AlerteMemoire portages = new AlerteMemoire();
    private final PrecautionMemoire precautions = new PrecautionMemoire();
    private final RecevoirMessageGestionnaire reception = new RecevoirMessageGestionnaire(memoire,
            new JournalMessagesGestionnaire(memoire, UUID::randomUUID, new HorlogeFixePatient(ActivitesFabrique.RECEPTION), evenement -> { }),
            new TraitementMessageGestionnaire(
                    new TraitementAdtGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins,
                            new TraitementDecesGestionnaire(voisins, voisins)),
                    new TraitementOruGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins, voisins),
                    new TraitementFusionGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins),
                    ActivitesFabrique.activites(voisins, portages, precautions)), new ParTransaction());

    @Test
    void doitRemettreLeRendezVousDuPatientConnuAuParcours() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S12", "M1"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("TRAITE", Optional.empty(), false));
        assertThat(voisins.rendezVousRecus()).containsExactly(new RendezVousRecuVue(patient, installation,
                new RendezVousRecuVue.Source(SOURCE, "RDV-77"), LocalDateTime.parse("2026-11-10T09:00"), Optional.of("CLIN-ORTHO"), false,
                false));
        assertThat(voisins.inscrits()).isEmpty();
    }

    @Test
    void doitMettreEnExceptionLeRendezVousDUnPatientInconnuSansLInscrire() {
        // Arrange
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S12", "M1"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("EXCEPTION", Optional.of("integration.patient-inconnu"), false));
        assertThat(voisins.inscrits()).isEmpty();
        assertThat(voisins.rendezVousRecus()).isEmpty();
    }

    @Test
    void doitDemanderLeSignalementDUnPorteur() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        portages.ajouter(AlerteFabrique.portage(locataire, porteur()));
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        recevoir("ERDV-HULL", RendezVousFabrique.type("S13", "M1"));

        // Assert
        assertThat(voisins.rendezVousRecus()).extracting(RendezVousRecuVue::estASignaler).containsExactly(true);
    }

    @Test
    void doitDemanderLeSignalementDUnUsagerSousPrecautions() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        precautions.ajouter(PrecautionFabrique.precaution(locataire, new PatientRef(patient), new InstallationRef(installation)));
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        recevoir("ERDV-HULL", RendezVousFabrique.type("S14", "M1"));

        // Assert
        assertThat(voisins.rendezVousRecus()).extracting(RendezVousRecuVue::estASignaler).containsExactly(true);
    }

    @Test
    void doitTransmettreUneAnnulationSansSignalement() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        portages.ajouter(AlerteFabrique.portage(locataire, porteur()));
        memoire.ajouter(connecteur("ERDV-HULL", false));
        recevoir("ERDV-HULL", RendezVousFabrique.type("S12", "M1"));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S15", "M2"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("TRAITE", Optional.empty(), false));
        assertThat(voisins.rendezVousRecus()).extracting(RendezVousRecuVue::estAnnule, RendezVousRecuVue::estASignaler)
                .containsExactly(tuple(false, true), tuple(true, false));
    }

    @Test
    void doitLaisserSansEffetUnRendezVousIdentiqueRecuSousUnAutreControle() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        memoire.ajouter(connecteur("ERDV-HULL", false));
        recevoir("ERDV-HULL", RendezVousFabrique.type("S12", "M1"));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S14", "M2"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("SANS_EFFET", Optional.empty(), false));
    }

    @Test
    void doitRattacherLeRendezVousALEtablissementDuLieuDansUnFluxConsolide() {
        // Arrange
        UUID hull = UUID.randomUUID();
        voisins.installation(hull, "HULL");
        voisins.patient("DOSSIER", "H-123", patient.toString());
        memoire.ajouter(connecteur("ECLINIBASE", true));

        // Act
        recevoir("ECLINIBASE", RendezVousFabrique.type("S12", "M1"));

        // Assert
        assertThat(voisins.rendezVousRecus()).extracting(RendezVousRecuVue::installationId).containsExactly(hull);
    }

    @Test
    void doitAccuserLAbsenceSansEffetNiException() {
        // Arrange
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S26", "M1"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("SANS_EFFET", Optional.empty(), false));
        assertThat(voisins.rendezVousRecus()).isEmpty();
    }

    @Test
    void doitMettreEnExceptionUnAutreEvenementDeRendezVous() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", patient.toString());
        memoire.ajouter(connecteur("ERDV-HULL", false));

        // Act
        ReceptionVue vue = recevoir("ERDV-HULL", RendezVousFabrique.type("S17", "M1"));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("EXCEPTION", Optional.of("integration.evenement-non-pris-en-charge"), false));
        assertThat(voisins.rendezVousRecus()).isEmpty();
    }

    private ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef porteur() {
        return new ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef(patient);
    }

    private Connecteur connecteur(String code, boolean estConsolide) {
        return new Connecteur(new ConnecteurId(UUID.randomUUID()), locataire, new Connecteur.Etat(new DefinitionConnecteur(
                new CodeConnecteur(code), new NomConnecteur(code)), new ParametresConnecteur(SOURCE, installation, "DOSSIER",
                Optional.of("NAM"), estConsolide), true));
    }

    private ReceptionVue recevoir(String connecteur, String contenu) {
        return reception.traiter(new RecevoirMessageCommande(locataire, connecteur, contenu));
    }

    /** Unité de travail transparente : le traitement s'y exécute directement. */
    private static final class ParTransaction implements UniteDeTravail {

        @Override
        public <T> T executer(Supplier<T> traitement) {
            return traitement.get();
        }
    }
}
