package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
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
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationFabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/** Réception d'une fusion A40 (ST-38, R-1 et R-2) : appliquée sans validation humaine, sans effet si le dossier absorbé est inconnu. */
class RecevoirFusionTest {

    private static final String A40 = Hl7Fabrique.adt("A40", "M1").identifiants("H-123^^^HULL^MR").fusion("H-999^^^HULL^MR");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID installation = UUID.randomUUID();
    private final IntegrationMemoire memoire = new IntegrationMemoire();
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final Connecteur connecteur = IntegrationFabrique.connecteur(locataire, "CLINIBASE-HULL", installation);
    private final RecevoirMessageGestionnaire reception = new RecevoirMessageGestionnaire(memoire,
            new JournalMessagesGestionnaire(memoire, UUID::randomUUID, new HorlogeFixePatient(Instant.parse("2026-11-02T13:31:00Z")),
                    evenement -> { }),
            new TraitementMessageGestionnaire(
                    new TraitementAdtGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins,
                            new TraitementDecesGestionnaire(voisins, voisins)),
                    new TraitementOruGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins, voisins),
                    new TraitementFusionGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins),
                    new TraitementActesGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins)), new ParTransaction());

    @BeforeEach
    void configurer() {
        memoire.ajouter(connecteur);
    }

    @Test
    void doitLaisserSansEffetUneFusionDontLeDossierAbsorbeEstInconnu() {
        // Act
        ReceptionVue vue = recevoir(A40);

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("SANS_EFFET", Optional.empty(), false));
        assertThat(voisins.fusions()).isEmpty();
        assertThat(voisins.inscrits()).isEmpty();
    }

    @Test
    void doitFusionnerDeuxDossiersConnusEnConsignantLOrigine() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", "survivant");
        voisins.patient("DOSSIER", "H-999", "absorbe");

        // Act
        ReceptionVue vue = recevoir(A40);

        // Assert
        assertThat(vue).isEqualTo(new ReceptionVue("TRAITE", Optional.empty(), false));
        assertThat(voisins.fusions()).containsExactly(new PortsVoisinsFixes.FusionRecue("survivant", "absorbe", "ADT A40 M1"));
    }

    @Test
    void doitInscrireLeSurvivantInconnuAvantDeFusionner() {
        // Arrange
        voisins.patient("DOSSIER", "H-999", "absorbe");

        // Act
        recevoir(A40);

        // Assert
        assertThat(voisins.inscrits()).hasSize(1);
        assertThat(voisins.fusions()).extracting(PortsVoisinsFixes.FusionRecue::survivant).containsExactly(PortsVoisinsFixes.PATIENT_INSCRIT);
    }

    @Test
    void doitLaisserSansEffetUneFusionDeDossiersDejaReunis() {
        // Arrange
        voisins.patient("DOSSIER", "H-123", "meme");
        voisins.patient("DOSSIER", "H-999", "meme");

        // Act
        ReceptionVue vue = recevoir(A40);

        // Assert
        assertThat(vue.statut()).isEqualTo("SANS_EFFET");
    }

    private ReceptionVue recevoir(String contenu) {
        return reception.traiter(new RecevoirMessageCommande(locataire, "CLINIBASE-HULL", contenu));
    }

    /** Unité de travail transparente : le traitement s'y exécute directement. */
    private static final class ParTransaction implements UniteDeTravail {

        @Override
        public <T> T executer(Supplier<T> traitement) {
            return traitement.get();
        }
    }
}
