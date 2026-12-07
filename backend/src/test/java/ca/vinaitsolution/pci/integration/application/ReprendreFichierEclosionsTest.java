package ca.vinaitsolution.pci.integration.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.integration.application.commande.ReprendreFichierEclosionsCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.CadreRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ChargerLotMigrationGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendreFichierEclosionsGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;
import ca.vinaitsolution.pci.integration.doublure.PortsVoisinsFixes;
import ca.vinaitsolution.pci.integration.doublure.RepriseMemoire;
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
 * Reprise des éclosions (ST-50) : provenance sans patient (R-3), confiance au port du module eclosion (CA-2, CA-4), rapport par
 * numéro et code (CA-5), doublons (CA-6), profondeur (CA-7), masquage (R-9).
 */
class ReprendreFichierEclosionsTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-05T15:00:00Z");
    private static final Acteur PILOTE = new Acteur("pilote-1");
    private static final String ENTETE = "numero,installations,categorie,agent,mesures,debut,cloture\n";

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PortsVoisinsFixes voisins = new PortsVoisinsFixes();
    private final RepriseMemoire memoire = new RepriseMemoire();
    private final List<EclosionReprisVue> confiees = new ArrayList<>();
    private final RepriseDEclosions eclosions = (tenant, reprise) -> {
        confiees.add(reprise);
        return switch (reprise.numero()) {
            case "DEJA" -> IssueRepriseEclosionVue.DOUBLON;
            case "PRIS" -> throw new NumeroDejaUtilise();
            case "INCONNUE" -> throw ValidationEchouee.surLeChamp("categorieId", "eclosion.reprise.categorie-sans-correspondance");
            default -> IssueRepriseEclosionVue.REPRISE;
        };
    };
    private final ReprendreFichierEclosionsGestionnaire reprise = new ReprendreFichierEclosionsGestionnaire(new CadreRepriseGestionnaire(
            voisins, voisins, memoire, new ChargerLotMigrationGestionnaire.Outils(horloge(), UUID::randomUUID)), eclosions);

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
        return reprise.traiter(new ReprendreFichierEclosionsCommande(locataire, fichier, new SaisieRepriseVue(null, " SPI ", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT),
                PILOTE));
    }

    @Test
    void doitConfierChaqueEclosionAuModuleEclosion() {
        // Act
        RepriseVue vue = reprendre(ENTETE + "E-1,HULL|GAT,COURTE,NORO,ISOL,2025-03-14,\nE-2,HULL,LONGUE,,,2025-01-06,2025-02-20\n");

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(2, 2, 0, 0, 0));
        assertThat(vue.nature()).isEqualTo("ECLOSION");
        assertThat(vue.chargeLe()).isEqualTo(MAINTENANT);
        assertThat(confiees.getFirst()).isEqualTo(new EclosionReprisVue("E-1", new EclosionReprisVue.Source("SPI", List.of("HULL", "GAT"),
                "COURTE", Optional.of("NORO"), List.of("ISOL")), new EclosionReprisVue.Periode(LocalDate.parse("2025-03-14"),
                Optional.empty()), "pilote-1"));
        assertThat(confiees.get(1).periode().cloture()).contains(LocalDate.parse("2025-02-20"));
        assertThat(memoire.toutes()).singleElement().satisfies(conservee -> assertThat(conservee.chargement().par()).isEqualTo(PILOTE));
    }

    private static final String FICHIER_MELANGE = ENTETE + "DEJA,HULL,COURTE,,,2025-03-14,\nPRIS,HULL,COURTE,,,2025-03-14,\n"
            + "INCONNUE,HULL,INCONNUE,,,2025-03-14,\nE-4,HULL,COURTE,,,2023-01-01,2024-01-01\nE-5,,COURTE,,,2025-03-14,\n"
            + "E-6,HULL,COURTE,,,2025-03-14,\n";

    @Test
    void doitCompterChaqueIssueDuFichier() {
        // Act
        RepriseVue vue = reprendre(FICHIER_MELANGE);

        // Assert
        assertThat(vue.volumes()).isEqualTo(new RepriseVue.Volumes(6, 1, 1, 1, 3));
    }

    @Test
    void doitRapporterChaqueLigneRejeteeParSonNumeroEtSonCodeSeulement() {
        // Arrange
        RepriseVue vue = reprendre(FICHIER_MELANGE);

        // Act
        Page<LigneRejeteeVue> rejets = new ListerRejetsRepriseGestionnaire(memoire).traiter(new ListerRejetsRepriseRequete(locataire,
                vue.id(), new Pagination(1, 20)));

        // Assert
        assertThat(rejets.elements()).containsExactly(new LigneRejeteeVue(3, "eclosion.numero.deja-utilise"),
                new LigneRejeteeVue(4, "eclosion.reprise.categorie-sans-correspondance"),
                new LigneRejeteeVue(6, "integration.reprise.valeur-manquante"));
    }

    @Test
    void doitLireUnFichierSelonLaDescriptionDuPilote() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue(null, "SPI", Optional.of(new SaisieRepriseVue.Description(";",
                Map.of("NUMERO", "no", "INSTALLATIONS", "sites", "CATEGORIE", "cat", "DEBUT", "depuis"), "dd/MM/yyyy")), SaisieRepriseVue.Portee.PAR_DEFAUT);

        // Act
        RepriseVue vue = reprise.traiter(new ReprendreFichierEclosionsCommande(locataire, "cat;no;sites;depuis\nCOURTE;E-1;HULL;14/03/2025",
                saisie, PILOTE));

        // Assert
        assertThat(vue.volumes().reprises()).isEqualTo(1);
        assertThat(confiees).singleElement().satisfies(repris -> assertThat(repris.periode().debut()).isEqualTo(LocalDate.parse("2025-03-14")));
    }

    @Test
    void doitRefuserUneDonneeQuiNAppartientPasAuxEclosions() {
        // Arrange
        SaisieRepriseVue saisie = new SaisieRepriseVue(null, "SPI", Optional.of(new SaisieRepriseVue.Description(",",
                Map.of("IDENTIFIANT", "dossier"), "yyyy-MM-dd")), SaisieRepriseVue.Portee.PAR_DEFAUT);
        ReprendreFichierEclosionsCommande commande = new ReprendreFichierEclosionsCommande(locataire, ENTETE, saisie, PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("description.colonnes", "integration.csv.champ-inconnu"));
    }

    /** R-3 : une éclosion ne désigne aucun patient ; seul le système source est exigé, avant toute lecture du fichier. */
    @Test
    void doitExigerLeSystemeSourceSansTypeDIdentifiant() {
        // Arrange
        ReprendreFichierEclosionsCommande commande = new ReprendreFichierEclosionsCommande(locataire, "", new SaisieRepriseVue(null,
                "SPI-0123456789-0123456789-ABCDE", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("systemeSource", "integration.reprise.systeme-source-invalide"));
        assertThat(memoire.toutes()).isEmpty();
    }

    @Test
    void doitRefuserUnSystemeSourceAbsent() {
        // Arrange
        ReprendreFichierEclosionsCommande commande = new ReprendreFichierEclosionsCommande(locataire, "", new SaisieRepriseVue(null,
                null, Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        List<ErreurChamp> refus = assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> reprise.traiter(commande))
                .actual().erreurs();

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("systemeSource", "integration.reprise.systeme-source-invalide"));
    }

    @Test
    void doitMasquerLeContenuDeLaCommande() {
        // Arrange
        ReprendreFichierEclosionsCommande commande = new ReprendreFichierEclosionsCommande(locataire, "CONTENU-SECRET",
                new SaisieRepriseVue(null, "SPI", Optional.empty(), SaisieRepriseVue.Portee.PAR_DEFAUT), PILOTE);

        // Act
        String texte = commande.toString();

        // Assert
        assertThat(texte).isEqualTo("ReprendreFichierEclosionsCommande[description=false, contenu=***]");
    }
}
