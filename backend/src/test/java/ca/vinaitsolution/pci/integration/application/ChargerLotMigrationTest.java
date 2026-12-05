package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.ChargerLotMigrationCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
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
import ca.vinaitsolution.pci.integration.application.requete.ListerLotsMigrationRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerLotsMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieCsvVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurDesactive;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurIntrouvable;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationFabrique;
import ca.vinaitsolution.pci.integration.doublure.IntegrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.LotsMigrationMemoire;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Lots de migration rejoués dans la réception courante (ST-10, CA-1 à CA-3, ADR 0023). */
class ChargerLotMigrationTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-18T13:00:00Z");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID installation = UUID.randomUUID();
    private final IntegrationMemoire memoire = new IntegrationMemoire();
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final LotsMigrationMemoire lots = new LotsMigrationMemoire();
    private final Connecteur connecteur = IntegrationFabrique.connecteur(locataire, "CLINIBASE-HULL", installation);
    private final RecevoirMessageGestionnaire reception = new RecevoirMessageGestionnaire(memoire,
            new JournalMessagesGestionnaire(memoire, UUID::randomUUID, horloge(), evenement -> { }),
            new TraitementMessageGestionnaire(
                    new TraitementAdtGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins,
                            new TraitementDecesGestionnaire(voisins, voisins)),
                    new TraitementOruGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins, voisins),
                    new TraitementFusionGestionnaire(new RapprochementPatientGestionnaire(voisins), voisins),
                    new TraitementActesGestionnaire(voisins, new RapprochementPatientGestionnaire(voisins), voisins)), new ParTransaction());
    private final ChargerLotMigrationGestionnaire chargement = new ChargerLotMigrationGestionnaire(memoire, reception, lots,
            new ChargerLotMigrationGestionnaire.Outils(horloge(), UUID::randomUUID));
    private final String lot = String.join("\n", "BHS|^~\\&|CLINIBASE", Hl7Fabrique.adt("A01", "HIST-1").texte(),
            Hl7Fabrique.adt("A01", "HIST-2").unite("XX").visite("V-2").texte(), "MSH|illisible", "BTS|3");

    @BeforeEach
    void configurer() {
        memoire.ajouter(connecteur);
        voisins.unite(installation, "URG");
    }

    private LotMigrationVue charger(String contenu) {
        return chargement.traiter(new ChargerLotMigrationCommande(locataire, "CLINIBASE-HULL", contenu, Optional.empty()));
    }

    @Test
    void doitRejouerLeLotEtProduireLeRapportDeReconciliation() {
        // Act
        LotMigrationVue rapport = charger(lot);

        // Assert
        assertThat(rapport.volumes()).isEqualTo(new LotMigrationVue.Volumes(3, 1, 0, 0, 2));
        assertThat(rapport.tauxRejet()).isEqualByComparingTo("66.67");
        assertThat(rapport.causes()).containsExactly(new LotMigrationVue.CauseVue("integration.message.illisible", 1, List.of("sans-controle")),
                new LotMigrationVue.CauseVue("integration.unite-inconnue", 1, List.of("HIST-2")));
        assertThat(rapport.chargeLe()).isEqualTo(MAINTENANT);
        assertThat(voisins.admissions()).hasSize(1);
    }

    @Test
    void doitCompterCommeDoublonUnMessageDejaTraiteAuRejeu() {
        // Arrange
        charger(lot);

        // Act
        LotMigrationVue rejeu = charger(lot);

        // Assert
        assertThat(rejeu.volumes().doublons()).isEqualTo(1);
        assertThat(rejeu.volumes().traites()).isZero();
        assertThat(voisins.admissions()).hasSize(1);
        assertThat(new ListerLotsMigrationGestionnaire(lots).traiter(new ListerLotsMigrationRequete(locataire, new Pagination(1, 20)))
                .total()).isEqualTo(2);
    }

    @Test
    void doitRefuserUnLotVideAvantToutTraitement() {
        // Arrange
        ChargerLotMigrationCommande commande = new ChargerLotMigrationCommande(locataire, "CLINIBASE-HULL", "BHS|x\nBTS|0", Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> chargement.traiter(commande));
    }

    @Test
    void doitRefuserUnConnecteurInconnu() {
        // Arrange
        ChargerLotMigrationCommande commande = new ChargerLotMigrationCommande(locataire, "INCONNU", lot, Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ConnecteurIntrouvable.class).isThrownBy(() -> chargement.traiter(commande));
    }

    @Test
    void doitRefuserUnConnecteurDesactive() {
        // Arrange
        connecteur.desactiver();
        memoire.mettreAJour(connecteur);
        ChargerLotMigrationCommande commande = new ChargerLotMigrationCommande(locataire, "CLINIBASE-HULL", lot, Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ConnecteurDesactive.class).isThrownBy(() -> chargement.traiter(commande));
    }

    @Test
    void doitTaireLeContenuDansLaTraceDeLaCommande() {
        // Act
        String trace = new ChargerLotMigrationCommande(locataire, "CLINIBASE-HULL", lot, Optional.empty()).toString();

        // Assert
        assertThat(trace).doesNotContain("Tremblay").contains("***");
    }

    /** Description du CSV d'essai (ST-29) : colonnes nommées en clair, événements du fichier rapprochés des événements HL7. */
    private static final SaisieCsvVue DESCRIPTION = new SaisieCsvVue(";", Map.of("EVENEMENT", "mouvement", "MOMENT", "quand",
            "DOSSIER", "dossier", "VISITE", "visite", "NOM", "nom", "PRENOM", "prenom", "NAISSANCE", "naissance", "UNITE", "unite"),
            Map.of("A01", "ADMISSION", "A02", "TRANSFERT"), null, null);
    private static final String CSV = String.join("\r\n", "mouvement;quand;dossier;visite;nom;prenom;naissance;unite",
            "ADMISSION;2025-01-10 08:30;D-100;V-100;Tremblay;Jeanne;1950-03-02;URG",
            "TRANSFERT;2025-01-11 09:00;D-100;V-100;Tremblay;Jeanne;1950-03-02;URG",
            "ADMISSION;10/01/2025;D-101;V-101;Gagnon;Paul;1960-01-01;URG");

    private LotMigrationVue chargerCsv(String contenu) {
        return chargement.traiter(new ChargerLotMigrationCommande(locataire, "CLINIBASE-HULL", contenu, Optional.of(DESCRIPTION)));
    }

    @Test
    void doitConvertirUnCsvDecritEnMouvementsRejouesEtRejeterSeulementLaLigneFautive() {
        // Act
        LotMigrationVue rapport = chargerCsv(CSV);

        // Assert
        assertThat(rapport.volumes()).isEqualTo(new LotMigrationVue.Volumes(3, 2, 0, 0, 1));
        assertThat(rapport.causes()).containsExactly(new LotMigrationVue.CauseVue("integration.csv.date-illisible", 1, List.of("ligne-4")));
        assertThat(voisins.admissions()).singleElement().satisfies(admission -> assertThat(admission.numeroVisite()).isEqualTo("V-100"));
        assertThat(voisins.passages()).hasSize(1);
    }

    @Test
    void doitCompterEnDoublonsLesLignesDUnCsvRecharge() {
        // Arrange
        chargerCsv(CSV);

        // Act
        LotMigrationVue rejeu = chargerCsv(CSV);

        // Assert
        assertThat(rejeu.volumes().doublons()).isEqualTo(2);
        assertThat(voisins.admissions()).hasSize(1);
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-11-18");
            }
        };
    }

    /** Unité de travail comptée : le traitement s'y exécute une fois par message appliqué. */
    private static final class ParTransaction implements UniteDeTravail {

        @Override
        public <T> T executer(Supplier<T> traitement) {
            return traitement.get();
        }
    }
}
