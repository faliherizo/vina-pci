package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import ca.vinaitsolution.pci.integration.application.commande.RecevoirMessageCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.JournalMessagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RapprochementPatientGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RecevoirMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementActesGestionnaire;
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
import ca.vinaitsolution.pci.integration.doublure.ActesFabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static ca.vinaitsolution.pci.integration.doublure.ActesFabrique.MOMENT;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Réception des actes {@code BAR^P12} (ST-46, CA-1 à CA-3) : patient rapproché comme pour un ADT, installation du connecteur ou de
 * l'établissement (flux consolidé, ST-30), actes remis au module exposition qui dit combien d'expositions il a créées.
 */
class RecevoirActesTest {

    private static final String SOURCE = "GIC";
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID installation = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final IntegrationMemoire memoire = new IntegrationMemoire();
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RecevoirMessageGestionnaire reception = new RecevoirMessageGestionnaire(memoire,
            new JournalMessagesGestionnaire(memoire, UUID::randomUUID, new HorlogeFixePatient(Instant.parse("2026-11-02T13:31:00Z")),
                    evenement -> { }),
            new TraitementMessageGestionnaire(
                    new TraitementAdtGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins,
                            new TraitementDecesGestionnaire(voisins, voisins)),
                    new TraitementOruGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins, voisins),
                    new TraitementFusionGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins),
                    new TraitementActesGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins)), new ParTransaction());

    @Test
    void doitRemettreLesActesDuPatientConnuAuModuleExposition() {
        // Arrange
        String connu = UUID.randomUUID().toString();
        voisins.patient("DOSSIER", "H-123", connu);
        voisins.correspondanceActe(locataire, SOURCE, "1VA53LA");
        memoire.ajouter(connecteur("GIC-HULL", false));

        // Act
        ReceptionVue vue = recevoir("GIC-HULL", ActesFabrique.message("P12", "M1", ActesFabrique.pr1("1VA53LA", MOMENT, "CH-12")));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("TRAITE", Optional.empty(), false));
        assertThat(voisins.actesRecus()).containsExactly(new ActesRecusVue(UUID.fromString(connu), installation, SOURCE,
                List.of(new ActesRecusVue.Acte("1VA53LA", LocalDateTime.parse("2026-11-02T08:30"), Optional.of("CH-12")))));
        assertThat(voisins.inscrits()).isEmpty();
    }

    @Test
    void doitInscrireLePatientInconnuAvantDeRemettreSesActes() {
        // Arrange
        memoire.ajouter(connecteur("GIC-HULL", false));

        // Act
        recevoir("GIC-HULL", ActesFabrique.message("P12", "M1", ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Assert
        assertThat(voisins.inscrits()).hasSize(1);
        assertThat(voisins.actesRecus()).extracting(ActesRecusVue::patientId)
                .containsExactly(UUID.fromString(PortsVoisinsFixes.PATIENT_INSCRIT));
    }

    @Test
    void doitRattacherLesActesALEtablissementDuMessageDansUnFluxConsolide() {
        // Arrange
        voisins.installation(hull, "HULL");
        memoire.ajouter(connecteur("ECLINIBASE", true));

        // Act
        recevoir("ECLINIBASE", ActesFabrique.message("P12", "M1", ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Assert
        assertThat(voisins.actesRecus()).extracting(ActesRecusVue::installationId).containsExactly(hull);
    }

    @Test
    void doitLaisserSansEffetDesActesSansCorrespondance() {
        // Arrange
        memoire.ajouter(connecteur("GIC-HULL", false));

        // Act
        ReceptionVue vue = recevoir("GIC-HULL", ActesFabrique.message("P12", "M1", ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("SANS_EFFET", Optional.empty(), false));
    }

    @Test
    void doitMettreEnExceptionUnEvenementDeFacturationAutreQueLesActes() {
        // Arrange
        memoire.ajouter(connecteur("GIC-HULL", false));

        // Act
        ReceptionVue vue = recevoir("GIC-HULL", ActesFabrique.message("P01", "M1", ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("EXCEPTION", Optional.of("integration.evenement-non-pris-en-charge"), false));
        assertThat(voisins.actesRecus()).isEmpty();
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
