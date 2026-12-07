package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePortagesCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CadreRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePortagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.requete.ListerReprisesRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerReprisesGestionnaire;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.domaine.exception.RepriseIntrouvable;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.integration.doublure.RepriseMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Reprise des portages (ST-47) : rapprochement du patient (R-3), confiance au port d'alerte, rapport (CA-5), doublons (CA-6), profondeur (CA-7). */
class ReprendrePortagesTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final String ENTETE = "identifiant,agent,debut,fin,motif_fin\n";
    private static final String PATIENT = UUID.randomUUID().toString();

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RepriseMemoire memoire = new RepriseMemoire();
    private final List<PortageReprisVue> confies = new ArrayList<>();
    private final RepriseDePortages alerte = (tenant, portage) -> {
        confies.add(portage);
        return switch (portage.source().agent()) {
            case "DEJA" -> IssueReprisePortageVue.DOUBLON;
            case "INCONNU" -> throw ValidationEchouee.surLeChamp("agent", "alerte.reprise.agent-sans-correspondance");
            case "PERDU" -> throw new RessourceIntrouvable("alerte.portage.introuvable");
            default -> IssueReprisePortageVue.REPRIS;
        };
    };
    private final ReprendrePortagesGestionnaire reprise = new ReprendrePortagesGestionnaire(
            new CadreRepriseGestionnaire(voisins, voisins, memoire, new ChargerLotMigrationGestionnaire.Outils(horloge(), UUID::randomUUID)),
            alerte);

    @BeforeEach
    void configurer() {
        voisins.type("DOSSIER", true);
        voisins.type("ANCIEN", false);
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
        return reprise.traiter(new ReprendrePortagesCommande(locataire, fichier, new SaisieRepriseVue("DOSSIER", " SPI ", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT),
                PILOTE));
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    void doitConfierChaquePortageRapprocheAuModuleAlerte() {
        // Act
        RepriseVue vue = reprendre(ENTETE + "D-1,SARM,2025-03-14,,\nD-1,ERV,2025-01-06,2025-06-30,NEG\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(2, 2, 0, 0, 0));
        assertThat(vue.nature()).isEqualTo("PORTAGE");
        assertThat(vue.chargeLe()).isEqualTo(MAINTENANT);
        assertThat(confies).hasSize(2).allSatisfy(portage -> {
            assertThat(portage.patient()).isEqualTo(UUID.fromString(PATIENT));
            assertThat(portage.source().systeme()).isEqualTo("SPI");
            assertThat(portage.auteur()).isEqualTo(PILOTE);
        });
        assertThat(confies.get(1).levee()).contains(new PortageReprisVue.Levee(LocalDate.parse("2025-06-30"), "NEG"));
        assertThat(memoire.toutes()).singleElement().satisfies(conservee -> assertThat(conservee.chargement().par()).isEqualTo(PILOTE));
    }

    @Test
    void doitRapporterChaqueLigneParSonNumeroEtSonCodeSansValeurDuFichier() {
        // Arrange
        String fichier = ENTETE + "INCONNU-9,SARM,2025-03-14,,\nD-2,SARM,2025-03-14,,\nD-1,INCONNU,2025-03-14,,\nD-1,DEJA,2025-03-14,,\n"
                + "D-1,SARM,2020-01-01,2021-01-01,NEG\nD-1,,2025-03-14,,\nD-1,PERDU,2025-03-14,,\n";

        // Act
        RepriseVue vue = reprendre(fichier);

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(7, 0, 1, 1, 5));
        assertThat(vue.tauxRejet()).isEqualByComparingTo(new BigDecimal("71.43"));
        Page<LigneRejeteeVue> rejets = new ListerRejetsRepriseGestionnaire(memoire).traiter(new ListerRejetsRepriseRequete(locataire,
                vue.id(), new Pagination(1, 20)));
        assertThat(rejets.elements()).containsExactly(new LigneRejeteeVue(2, "integration.reprise.patient-introuvable"),
                new LigneRejeteeVue(3, "integration.reprise.patient-ambigu"), new LigneRejeteeVue(4, "alerte.reprise.agent-sans-correspondance"),
                new LigneRejeteeVue(7, "integration.reprise.valeur-manquante"), new LigneRejeteeVue(8, "alerte.portage.introuvable"));
    }

    @Test
    void doitRefuserUnTypeDIdentifiantInactifEtUnSystemeSourceInvalide() {
        // Arrange
        ReprendrePortagesCommande commande = new ReprendrePortagesCommande(locataire, ENTETE + "D-1,SARM,2025-03-14,,",
                new SaisieRepriseVue("ANCIEN", "S".repeat(31), Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise.traiter(commande));

        // Assert
        assertThat(refus).containsExactly(
                new ErreurChamp("typeIdentifiant", "integration.reprise.type-identifiant-inconnu"),
                new ErreurChamp("systemeSource", "integration.reprise.systeme-source-invalide"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {" "})
    void doitExigerLeTypeDIdentifiantEtLeSystemeSource(String absent) {
        // Arrange
        ReprendrePortagesCommande commande = new ReprendrePortagesCommande(locataire, ENTETE + "D-1,SARM,2025-03-14,,",
                new SaisieRepriseVue(absent, absent, Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise.traiter(commande));

        // Assert
        assertThat(refus).extracting(ErreurChamp::champ).containsExactly("typeIdentifiant", "systemeSource");
    }

    @Test
    void doitLireUnFichierSelonLaDescriptionDuPilote() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(";",
                Map.of("IDENTIFIANT", "dossier", "AGENT", "germe", "DEBUT", "depuis"), "dd/MM/yyyy")), SaisieRepriseVue.Portee.PAR_DEFAUT);

        // Act
        RepriseVue vue = reprise.traiter(new ReprendrePortagesCommande(locataire, "germe;dossier;depuis\nSARM;D-1;14/03/2025", saisie, PILOTE));

        // Assert
        assertThat(vue.volumes().reprises()).isEqualTo(1);
        assertThat(confies).singleElement().satisfies(portage -> assertThat(portage.debut()).isEqualTo(LocalDate.parse("2025-03-14")));
    }

    @Test
    void doitListerLesReprisesDuTenantEtTaireCelleDUnAutre() {
        // Arrange
        RepriseVue vue = reprendre(ENTETE + "D-1,SARM,2025-03-14,,\n");
        ListerRejetsRepriseRequete autreTenant = new ListerRejetsRepriseRequete(new LocataireId(UUID.randomUUID()), vue.id(),
                new Pagination(1, 20));

        // Act
        Page<RepriseVue> page = new ListerReprisesGestionnaire(memoire).traiter(new ListerReprisesRequete(locataire, new Pagination(1, 20)));

        // Assert
        assertThat(page.elements()).extracting(RepriseVue::id).containsExactly(vue.id());
        assertThatExceptionOfType(RepriseIntrouvable.class).isThrownBy(() -> new ListerRejetsRepriseGestionnaire(memoire).traiter(autreTenant));
    }

    @Test
    void doitMasquerLeContenuDeLaCommande() {
        // Arrange
        ReprendrePortagesCommande commande = new ReprendrePortagesCommande(locataire, "NAM-SECRET", new SaisieRepriseVue("DOSSIER", "SPI",
                Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        String texte = commande.toString();

        // Assert
        assertThat(texte).isEqualTo("ReprendrePortagesCommande[description=false, contenu=***]");
    }

    private RepriseVue reprendreAvecIdentite(String lignes) {
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(";",
                Map.of("IDENTIFIANT", "dossier", "AGENT", "agent", "DEBUT", "debut", "NOM", "nom", "PRENOM", "prenom",
                        "NAISSANCE", "naissance"), "yyyy-MM-dd")), SaisieRepriseVue.Portee.PAR_DEFAUT);
        return reprise.traiter(new ReprendrePortagesCommande(locataire, "dossier;agent;debut;nom;prenom;naissance\n" + lignes, saisie,
                PILOTE));
    }

    /** ST-53, CA-2 : patient introuvable et identité complète → dossier créé sous le type choisi, puis portage confié. */
    @Test
    void doitCreerLePatientAbsent() {
        // Act
        RepriseVue vue = reprendreAvecIdentite("ABSENT-1;SARM;2025-03-14;Tremblay;Lise;1950-05-02\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(1, 1, 0, 0, 0));
        assertThat(voisins.inscrits()).singleElement().isEqualTo(new PatientSourceVue("Tremblay", "Lise", LocalDate.parse("1950-05-02"),
                List.of(new PatientSourceVue.Identifiant("DOSSIER", Optional.empty(), "ABSENT-1")), Optional.empty()));
        assertThat(confies).singleElement().satisfies(portage ->
                assertThat(portage.patient()).isEqualTo(UUID.fromString(PortsVoisinsFixes.PATIENT_INSCRIT)));
    }

    /** ST-53, CA-5 : patient trouvé → aucun dossier créé ; ambigu ou introuvable sans identité → rejet comme avant. */
    @Test
    void doitPreferLePatientTrouve() {
        // Act
        RepriseVue vue = reprendreAvecIdentite("D-1;SARM;2025-03-14;Tremblay;Lise;1950-05-02\nD-2;SARM;2025-03-14;Roy;Paul;1960-01-01\n"
                + "ABSENT-2;SARM;2025-03-14;;;\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(3, 1, 0, 0, 2));
        assertThat(voisins.inscrits()).isEmpty();
        assertThat(confies).singleElement().satisfies(portage -> assertThat(portage.patient()).isEqualTo(UUID.fromString(PATIENT)));
    }

    /** ST-53, CA-6 : un refus du module patient rejette la ligne avec son code, sans confier le portage. */
    @Test
    void doitRejeterUnRefusDInscription() {
        // Arrange
        voisins.refuserLesInscriptions(() -> ValidationEchouee.surLeChamp("naissance", "patient.naissance-future"));

        // Act
        RepriseVue vue = reprendreAvecIdentite("ABSENT-1;SARM;2025-03-14;Tremblay;Lise;2030-05-02\n");

        // Assert
        Page<LigneRejeteeVue> rejets = new ListerRejetsRepriseGestionnaire(memoire).traiter(new ListerRejetsRepriseRequete(locataire,
                vue.id(), new Pagination(1, 20)));
        assertThat(rejets.elements()).containsExactly(new LigneRejeteeVue(2, "patient.naissance-future"));
        assertThat(confies).isEmpty();
    }
}
