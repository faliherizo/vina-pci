package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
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
import ca.vinaitsolution.pci.integration.domaine.valeur.CodeConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ConnecteurId;
import ca.vinaitsolution.pci.integration.domaine.valeur.DefinitionConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.NomConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.ParametresConnecteur;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/** Flux d'admission consolidé (ST-30, addenda 02, B-22) : l'installation de chaque message est celle de son établissement PV1-3.4. */
class ConnecteurConsolideTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final IntegrationMemoire memoire = new IntegrationMemoire();
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RecevoirMessageGestionnaire reception = new RecevoirMessageGestionnaire(memoire,
            new JournalMessagesGestionnaire(memoire, UUID::randomUUID, horloge(), evenement -> { }),
            new TraitementMessageGestionnaire(
                    new TraitementAdtGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins,
                            new TraitementDecesGestionnaire(voisins, voisins)),
                    new TraitementOruGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins, voisins),
                    new TraitementFusionGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins),
                    new TraitementActesGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins)), new Directe());

    @BeforeEach
    void configurer() {
        voisins.installation(hull, "HULL");
        voisins.installation(gatineau, "GATINEAU");
        voisins.unite(hull, "URG");
        voisins.unite(gatineau, "URG");
        memoire.ajouter(connecteur("ECLINIBASE", true));
        memoire.ajouter(connecteur("CLINIBASE-HULL", false));
    }

    private Connecteur connecteur(String code, boolean estConsolide) {
        return new Connecteur(new ConnecteurId(UUID.randomUUID()), locataire, new Connecteur.Etat(new DefinitionConnecteur(
                new CodeConnecteur(code), new NomConnecteur(code)), new ParametresConnecteur("CLINIBASE", hull, "DOSSIER",
                Optional.of("NAM"), estConsolide), true));
    }

    private ReceptionVue recevoir(String connecteur, Hl7Fabrique message) {
        return reception.traiter(new RecevoirMessageCommande(locataire, connecteur, message.texte()));
    }

    @Test
    void doitOuvrirLeSejourDansLInstallationDeLEtablissementRecu() {
        // Act
        ReceptionVue issue = recevoir("ECLINIBASE", Hl7Fabrique.adt("A01", "C-1").etablissement("GATINEAU"));

        // Assert
        assertThat(issue.statut()).isEqualTo("TRAITE");
        assertThat(voisins.admissions()).singleElement().satisfies(admission ->
                assertThat(admission.installationId()).isEqualTo(gatineau.toString()));
    }

    @Test
    void doitMettreEnExceptionUnEtablissementInconnuDuTenant() {
        // Act
        ReceptionVue issue = recevoir("ECLINIBASE", Hl7Fabrique.adt("A01", "C-2").etablissement("MANIWAKI"));

        // Assert
        assertThat(issue.statut()).isEqualTo("EXCEPTION");
        assertThat(issue.motif()).contains("integration.installation-inconnue");
        assertThat(voisins.admissions()).isEmpty();
    }

    @Test
    void doitIgnorerLEtablissementPourUnConnecteurNonConsolide() {
        // Act
        recevoir("CLINIBASE-HULL", Hl7Fabrique.adt("A01", "C-3").etablissement("GATINEAU"));

        // Assert
        assertThat(voisins.admissions()).singleElement().satisfies(admission ->
                assertThat(admission.installationId()).isEqualTo(hull.toString()));
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-12-01T13:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-01");
            }
        };
    }

    /** Exécution directe, sans transaction. */
    private static final class Directe implements UniteDeTravail {

        @Override
        public <T> T executer(Supplier<T> traitement) {
            return traitement.get();
        }
    }
}
