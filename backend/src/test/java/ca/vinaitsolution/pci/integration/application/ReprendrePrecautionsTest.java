package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePrecautionsCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CadreRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePrecautionsGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.integration.doublure.RepriseMemoire;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Reprise des précautions (ST-48) : rapprochement du patient (R-3), confiance au port du module precaution (CA-2, CA-4), rapport sans
 * valeur du fichier (CA-5), doublons (CA-6), profondeur (CA-7), masquage (R-9).
 */
class ReprendrePrecautionsTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final String ENTETE = "identifiant,installation,type,motif,debut,fin,motif_levee\n";
    private static final String PATIENT = UUID.randomUUID().toString();

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RepriseMemoire memoire = new RepriseMemoire();
    private final List<PrecautionReprisVue> confiees = new ArrayList<>();
    private final RepriseDePrecautions precautions = (tenant, precaution) -> {
        confiees.add(precaution);
        return switch (precaution.source().type()) {
            case "DEJA" -> IssueReprisePrecautionVue.DOUBLON;
            case "INCONNU" -> throw ValidationEchouee.surLeChamp("typeId", "precaution.reprise.type-sans-correspondance");
            default -> IssueReprisePrecautionVue.REPRISE;
        };
    };
    private final ReprendrePrecautionsGestionnaire reprise = new ReprendrePrecautionsGestionnaire(new CadreRepriseGestionnaire(voisins, voisins, memoire,
            new ChargerLotMigrationGestionnaire.Outils(horloge(), UUID::randomUUID)), precautions);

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
        return reprise.traiter(new ReprendrePrecautionsCommande(locataire, fichier, new SaisieRepriseVue("DOSSIER", " SPI ", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT),
                PILOTE));
    }

    @Test
    void doitConfierChaquePrecautionRapprocheeAuModulePrecaution() {
        // Act
        RepriseVue vue = reprendre(ENTETE + "D-1,HULL,CONTACT,SARM,2025-03-14 08:30,,\nD-1,HULL,GOUTTES,GRIPPE,2025-01-06 14:00,"
                + "2025-01-13 09:00,FIN\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(2, 2, 0, 0, 0));
        assertThat(vue.nature()).isEqualTo("PRECAUTION");
        assertThat(vue.chargeLe()).isEqualTo(MAINTENANT);
        assertThat(confiees.getFirst()).isEqualTo(new PrecautionReprisVue(UUID.fromString(PATIENT),
                new PrecautionReprisVue.Source("SPI", "HULL", "CONTACT", "SARM"), LocalDateTime.parse("2025-03-14T08:30"), Optional.empty()));
        assertThat(confiees.get(1).levee()).contains(new PrecautionReprisVue.Levee(LocalDateTime.parse("2025-01-13T09:00"), "FIN"));
        assertThat(memoire.toutes()).singleElement().satisfies(conservee -> assertThat(conservee.chargement().par()).isEqualTo(PILOTE));
    }

    private static final String FICHIER_MELANGE = ENTETE + "INCONNU-9,HULL,CONTACT,SARM,2025-03-14 08:30,,\n"
            + "D-2,HULL,CONTACT,SARM,2025-03-14 08:30,,\nD-1,HULL,INCONNU,SARM,2025-03-14 08:30,,\nD-1,HULL,DEJA,SARM,2025-03-14 08:30,,\n"
            + "D-1,HULL,CONTACT,SARM,2020-01-01 08:00,2021-01-01 08:00,FIN\nD-1,,CONTACT,SARM,2025-03-14 08:30,,\n";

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
                new LigneRejeteeVue(4, "precaution.reprise.type-sans-correspondance"),
                new LigneRejeteeVue(7, "integration.reprise.valeur-manquante"));
    }

    @Test
    void doitLireUnFichierSelonLaDescriptionDuPilote() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(";",
                Map.of("IDENTIFIANT", "dossier", "INSTALLATION", "site", "TYPE", "isolement", "MOTIF", "raison", "DEBUT", "depuis"),
                "dd/MM/yyyy")), SaisieRepriseVue.Portee.PAR_DEFAUT);

        // Act
        RepriseVue vue = reprise.traiter(new ReprendrePrecautionsCommande(locataire, "isolement;dossier;site;raison;depuis\n"
                + "CONTACT;D-1;HULL;SARM;14/03/2025", saisie, PILOTE));

        // Assert
        assertThat(vue.volumes().reprises()).isEqualTo(1);
        assertThat(confiees).singleElement().satisfies(precaution ->
                assertThat(precaution.debut()).isEqualTo(LocalDateTime.parse("2025-03-14T00:00")));
    }

    @Test
    void doitRefuserUneDonneeQuiNAppartientPasAuxPrecautions() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(",",
                Map.of("AGENT", "germe"), "yyyy-MM-dd")), SaisieRepriseVue.Portee.PAR_DEFAUT);
        ReprendrePrecautionsCommande commande = new ReprendrePrecautionsCommande(locataire, ENTETE, saisie, PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.csv.champ-inconnu"));
    }

    @Test
    void doitExigerLaProvenanceAvantDeLireLeFichier() {
        // Arrange
        ReprendrePrecautionsCommande commande = new ReprendrePrecautionsCommande(locataire, "", new SaisieRepriseVue("NAS", "SPI",
                Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("typeIdentifiant", "integration.reprise.type-identifiant-inconnu"));
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitMasquerLeContenuDeLaCommande() {
        // Arrange
        ReprendrePrecautionsCommande commande = new ReprendrePrecautionsCommande(locataire, "NAM-SECRET", new SaisieRepriseVue("DOSSIER",
                "SPI", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        String texte = commande.toString();

        // Assert
        assertThat(texte).isEqualTo("ReprendrePrecautionsCommande[description=false, contenu=***]");
    }

    @Test
    void doitMasquerLIdentifiantDUneLigneARapprocher() {
        // Arrange
        CadreRepriseGestionnaire.LigneDuPatient ligne = new CadreRepriseGestionnaire.LigneDuPatient(5, "NAM-SECRET", Optional.empty());

        // Act
        String texte = ligne.toString();

        // Assert
        assertThat(texte).isEqualTo("LigneDuPatient[numero=5, identifiant=***]");
    }

    /** ST-53, CA-2 : précaution d'un usager absent dont l'identité est désignée → dossier créé, puis précaution confiée. */
    @Test
    void doitCreerLePatientAbsent() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue("DOSSIER", "SPI", Optional.of(new SaisieRepriseVue.Description(",",
                Map.of("IDENTIFIANT", "identifiant", "INSTALLATION", "installation", "TYPE", "type", "MOTIF", "motif", "DEBUT", "debut",
                        "NOM", "nom", "PRENOM", "prenom", "NAISSANCE", "naissance"), "yyyy-MM-dd HH:mm")), SaisieRepriseVue.Portee.PAR_DEFAUT);
        String fichier = "identifiant,installation,type,motif,debut,nom,prenom,naissance\n"
                + "ABSENT-1,HULL,CONTACT,SARM,2025-03-14 08:30,Tremblay,Lise,1950-05-02\n";

        // Act
        RepriseVue vue = reprise.traiter(new ReprendrePrecautionsCommande(locataire, fichier, saisie, PILOTE));

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(1, 1, 0, 0, 0));
        assertThat(voisins.inscrits()).singleElement().satisfies(inscrit -> assertThat(inscrit.dateNaissance()).isEqualTo(LocalDate.parse("1950-05-02")));
        assertThat(confiees).singleElement().satisfies(precaution ->
                assertThat(precaution.patient()).isEqualTo(UUID.fromString(PortsVoisinsFixes.PATIENT_INSCRIT)));
    }
}
