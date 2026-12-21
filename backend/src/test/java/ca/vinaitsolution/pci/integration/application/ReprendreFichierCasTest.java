package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.ReprendreFichierCasCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CadreRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendreFichierCasGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.integration.doublure.RepriseMemoire;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Reprise des cas de surveillance (ST-49) : rapprochement du patient (R-3), confiance au port du module surveillance (CA-2, CA-4),
 * rapport sans valeur du fichier (CA-5), doublons (CA-6), profondeur (CA-7), masquage (R-9).
 */
class ReprendreFichierCasTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final String ENTETE = "identifiant,installation,programme,etat,debut\n";
    private static final String PATIENT = UUID.randomUUID().toString();

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RepriseMemoire memoire = new RepriseMemoire();
    private final List<CasReprisVue> confies = new ArrayList<>();
    private final RepriseDeCas cas = (tenant, repris) -> {
        confies.add(repris);
        return switch (repris.source().programme()) {
            case "DEJA" -> IssueRepriseCasVue.DOUBLON;
            case "INCONNU" -> throw ValidationEchouee.surLeChamp("programmeId", "surveillance.reprise.programme-sans-correspondance");
            default -> IssueRepriseCasVue.REPRISE;
        };
    };
    private final ReprendreFichierCasGestionnaire reprise = new ReprendreFichierCasGestionnaire(new CadreRepriseGestionnaire(voisins,
            voisins, memoire, new ChargerLotMigrationGestionnaire.Outils(horloge(), UUID::randomUUID)), cas);

    @BeforeEach
    void configurer() {
        voisins.type("DOSSIER", true);
        voisins.patient("DOSSIER", "D-1", PATIENT);
        voisins.patient("DOSSIER", "D-2", UUID.randomUUID().toString(), UUID.randomUUID().toString());
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-05");
            }
        };
    }

    private RepriseVue reprendre(String fichier) {
        return reprise.traiter(new ReprendreFichierCasCommande(locataire, fichier, new SaisieRepriseVue("DOSSIER", " SPI ", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT),
                PILOTE));
    }

    @Test
    void doitConfierChaqueCasRapprocheAuModuleSurveillance() {
        // Act
        RepriseVue vue = reprendre(ENTETE + "D-1,HULL,BSARM,CONF,2025-03-14\nD-1,HULL,DACD,EXCLU,2025-01-06\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(2, 2, 0, 0, 0));
        assertThat(vue.nature()).isEqualTo("CAS");
        assertThat(vue.chargeLe()).isEqualTo(MAINTENANT);
        assertThat(confies.getFirst()).isEqualTo(new CasReprisVue(UUID.fromString(PATIENT),
                new CasReprisVue.Source("SPI", "HULL", "BSARM", "CONF"), LocalDate.parse("2025-03-14"), "pilote-1"));
        assertThat(memoire.toutes()).singleElement().satisfies(conservee -> assertThat(conservee.chargement().par()).isEqualTo(PILOTE));
    }

    private static final String FICHIER_MELANGE = ENTETE + "INCONNU-9,HULL,BSARM,CONF,2025-03-14\nD-2,HULL,BSARM,CONF,2025-03-14\n"
            + "D-1,HULL,INCONNU,CONF,2025-03-14\nD-1,HULL,DEJA,CONF,2025-03-14\nD-1,HULL,BSARM,CONF,2021-01-01\nD-1,,BSARM,CONF,2025-03-14\n";

    @Test
    void doitCompterChaqueIssueDuFichier() {
        // Act
        RepriseVue vue = reprendre(FICHIER_MELANGE);

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(6, 0, 1, 1, 4));
    }

    @Test
    void doitRapporterChaqueLigneRejeteeParSonNumeroEtSonCodeSeulement() {
        // Arrange
        RepriseVue vue = reprendre(FICHIER_MELANGE);

        // Act
        Page<LigneRejeteeVue> rejets = new ListerRejetsRepriseGestionnaire(memoire).traiter(new ListerRejetsRepriseRequete(locataire,
                vue.id(), new Pagination(1, 20)));

        // Assert
        assertThat(rejets.elements()).containsExactly(new LigneRejeteeVue(2, "integration.reprise.patient-introuvable"),
                new LigneRejeteeVue(3, "integration.reprise.patient-ambigu"),
                new LigneRejeteeVue(4, "surveillance.reprise.programme-sans-correspondance"),
                new LigneRejeteeVue(7, "integration.reprise.valeur-manquante"));
    }

    @Test
    void doitLireUnFichierSelonLaDescriptionDuPilote() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(";",
                Map.of("IDENTIFIANT", "dossier", "INSTALLATION", "site", "PROGRAMME", "prog", "ETAT", "statut", "DEBUT", "depuis"),
                "dd/MM/yyyy")), SaisieRepriseVue.Portee.PAR_DEFAUT);

        // Act
        RepriseVue vue = reprise.traiter(new ReprendreFichierCasCommande(locataire, "statut;dossier;site;prog;depuis\n"
                + "CONF;D-1;HULL;BSARM;14/03/2025", saisie, PILOTE));

        // Assert
        assertThat(vue.volumes().reprises()).isEqualTo(1);
        assertThat(confies).singleElement().satisfies(repris -> assertThat(repris.debut()).isEqualTo(LocalDate.parse("2025-03-14")));
    }

    @Test
    void doitRefuserUneDonneeQuiNAppartientPasAuxCas() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(",",
                Map.of("AGENT", "germe"), "yyyy-MM-dd")), SaisieRepriseVue.Portee.PAR_DEFAUT);
        ReprendreFichierCasCommande commande = new ReprendreFichierCasCommande(locataire, ENTETE, saisie, PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.csv.champ-inconnu"));
    }

    @Test
    void doitExigerLaProvenanceAvantDeLireLeFichier() {
        // Arrange
        ReprendreFichierCasCommande commande = new ReprendreFichierCasCommande(locataire, "", new SaisieRepriseVue("DOSSIER", " ",
                Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("systemeSource", "integration.reprise.systeme-source-invalide"));
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitAccepterUnSystemeSourceDeTrenteCaracteres() {
        // Arrange
        String systeme = "S".repeat(30);
        ReprendreFichierCasCommande commande = new ReprendreFichierCasCommande(locataire, ENTETE + "D-1,HULL,BSARM,CONF,2025-03-14\n",
                new SaisieRepriseVue("DOSSIER", systeme, Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        reprise.traiter(commande);

        // Assert
        assertThat(confies.getFirst().source().systeme()).isEqualTo(systeme);
    }

    @Test
    void doitMasquerLeContenuDeLaCommande() {
        // Arrange
        ReprendreFichierCasCommande commande = new ReprendreFichierCasCommande(locataire, "NAM-SECRET", new SaisieRepriseVue("DOSSIER",
                "SPI", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        String texte = commande.toString();

        // Assert
        assertThat(texte).isEqualTo("ReprendreFichierCasCommande[description=false, contenu=***]");
    }
}
