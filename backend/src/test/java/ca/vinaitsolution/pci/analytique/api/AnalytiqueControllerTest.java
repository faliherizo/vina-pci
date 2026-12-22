package ca.vinaitsolution.pci.analytique.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-08 de bout en bout sur PostgreSQL réel : taux pour 1 000 patients-jours (CA-1) et sa révision (CA-5), courbe (CA-4), export
 * dé-identifié par défaut (CA-2), export nominatif motivé et consigné (CA-3), portée et autre tenant (CA-T), permissions ; ST-16 b :
 * cas rattachés au séjour en cours, taux ventilés par médecin (CA-5, CA-6) et par période financière (CA-7, CA-8) ; ST-27 : ventilation
 * croisée avec les périodes de l'exercice (CA-1, CA-2, CA-4) ; ST-36 b : ventilation par unité de soins, par clientèle et par tranche
 * d'âge du tenant.
 */
class AnalytiqueControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String INDICATEURS = "/api/v1/analytique/indicateurs";
    private static final String EXPORT_CAS = "/api/v1/analytique/exports/cas";
    private static final String EXERCICES = "/api/v1/analytique/exercices";
    private static final String MARS = "&debut=2026-03-01&fin=2026-03-31";
    private static final String TRANCHES_AGE = "/api/v1/analytique/tranches-age";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "surveillance.lire", "surveillance.administrer", "surveillance.declarer", "surveillance.valider",
            "analytique.lire", "analytique.administrer");
    private final String analyste = Jetons.porteur(locataire, "analytique.lire");
    private final String enqueteuse = Jetons.porteur(locataire, "analytique.lire", "analytique.exporter-nominatif");
    private final String direction = Jetons.porteur(locataire, "analytique.lire", "analytique.ventiler-medecin");
    private String installation;
    private String patient;
    private String programme;
    private String confirme;
    private String motif;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.recevoir"))
                .contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202603100800")))
                .andExpect(jsonPath("$.statut").value("TRAITE"));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String programmes = catalogue("programme");
        programme = valeur(programmes, "SARM");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        String etats = catalogue("etat-cas");
        String aValider = valeur(etats, "A-VALIDER");
        confirme = valeur(etats, "CONFIRME");
        String motifs = catalogue("motif-decision");
        motif = valeur(motifs, "CRITERES-REMPLIS");
        envoyer(administrateur, "/api/v1/surveillance/parametres/workflow/catalogues", "{\"catalogueEtatsId\": \"" + etats
                + "\", \"catalogueMotifsId\": \"" + motifs + "\"}").andExpect(status().isNoContent());
        envoyer(administrateur, "/api/v1/surveillance/parametres/workflow/regles", "{\"etatInitialId\": \"" + aValider
                + "\", \"transitions\": [{\"departId\": \"" + aValider + "\", \"arriveeId\": \"" + confirme + "\"}]}")
                .andExpect(status().isNoContent());
        confirmer(declarer("2026-03-12"));
        confirmer(declarer("2026-03-20"));
        declarer("2026-03-21");
    }

    @Test
    void doitCalculerLeTauxPourMillePatientsJoursAvecSaDefinition() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = lire(analyste, resultat(indicateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.numerateur").value(2)).andExpect(jsonPath("$.denominateur").value(22))
                .andExpect(jsonPath("$.valeur").value(90.91)).andExpect(jsonPath("$.indicateur.version").value(1))
                .andExpect(jsonPath("$.indicateur.code").value("sarm-1000")).andExpect(jsonPath("$.installationId").value(installation));
    }

    @Test
    void doitAfficherLaNouvelleVersionApresRevisionDeLaFormule() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = envoyer(administrateur, INDICATEURS + "/" + indicateur + "/revision", formule("[]", 100));

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(analyste, resultat(indicateur)).andExpect(jsonPath("$.numerateur").value(3)).andExpect(jsonPath("$.valeur").value(13.64))
                .andExpect(jsonPath("$.indicateur.version").value(2));
        lire(analyste, INDICATEURS).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].multiplicateur").value(100));
    }

    @Test
    void doitTracerLaCourbeHebdomadaireEtLaVentilation() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, "/api/v1/analytique/courbe?programmeId=" + programme + MARS + "&granularite=SEMAINE");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.points", hasSize(5)))
                .andExpect(jsonPath("$.points[1].cas").value(1)).andExpect(jsonPath("$.points[2].cas").value(2))
                .andExpect(jsonPath("$.ventilation[0].installationId").value(installation)).andExpect(jsonPath("$.ventilation[0].cas").value(3));
        lire(analyste, "/api/v1/analytique/courbe?programmeId=" + programme + MARS + "&granularite=MOIS").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("granularite"));
    }

    @Test
    void doitExporterDeIdentifieSansPermissionNominativeNiJournal() throws Exception {
        // Act
        ResultActions reponse = envoyer(analyste, EXPORT_CAS, exportCas("csv", true, "Enquête"));

        // Assert
        String contenu = reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/csv")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("cas-2026-03-01_2026-03-31.csv")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(contenu).contains("\"Patient\"").contains("\"P-").doesNotContain("Tremblay").doesNotContain(patient);
        assertThat(journal()).isZero();
    }

    /** ST-08 bis, CA-5 : sans la permission nominative, la liste des cas en PDF est dé-identifiée et rien n'est consigné. */
    @Test
    void doitExporterLaListeDesCasEnPdfDeIdentifiee() throws Exception {
        // Act
        ResultActions reponse = envoyer(analyste, EXPORT_CAS, exportCas("pdf", true, "Comité de direction"));

        // Assert
        byte[] contenu = reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/pdf")))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(contenu, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(textePdf(contenu)).contains("P-").doesNotContain("Tremblay");
        assertThat(journal()).isZero();
    }

    @Test
    void doitConsignerChaquePatientAvantDeRemettreUnExportNominatif() throws Exception {
        // Act
        ResultActions reponse = envoyer(enqueteuse, EXPORT_CAS, exportCas("xlsx", true, "Enquête d'éclosion"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("spreadsheetml")));
        assertThat(proprietaire().sql("SELECT nature, motif FROM audit.consultation_sensible WHERE locataire_id = ? AND patient_id = ?")
                .params(locataire, UUID.fromString(patient)).query().singleRow())
                .containsEntry("nature", "EXPORT_NOMINATIF").containsEntry("motif", "Enquête d'éclosion");
        envoyer(enqueteuse, EXPORT_CAS, exportCas("csv", true, " ")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("motif"));
    }

    @Test
    void doitExporterLeResultatDansChaqueFormat() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[]", 1000);

        // Act
        ResultActions reponse = lire(analyste, resultat(indicateur).replace("/resultat?", "/resultat/export?") + "&format=docx");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("wordprocessingml")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("indicateur-sarm-1000-2026-03-01_2026-03-31.docx")));
        lire(analyste, resultat(indicateur).replace("/resultat?", "/resultat/export?") + "&format=pptx")
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("presentationml")));
        lire(analyste, resultat(indicateur).replace("/resultat?", "/resultat/export?") + "&format=pdf")
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/pdf")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString(".pdf")));
        lire(analyste, resultat(indicateur).replace("/resultat?", "/resultat/export?") + "&format=odt").andExpect(status().isBadRequest());
        lire(analyste, resultat(UUID.randomUUID().toString()).replace("/resultat?", "/resultat/export?") + "&format=csv")
                .andExpect(status().isNotFound());
    }

    @Test
    void doitOffrirLeResultatEnFluxCsvPourExcel() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[]", 1000);

        // Act
        ResultActions reponse = lire(analyste, resultat(indicateur).replace("/indicateurs/", "/flux/indicateurs/").replace("/resultat?", "?"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/csv")));
    }

    @Test
    void doitOffrirLaListeDesCasEnFluxCsvDeIdentifiePourExcel() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, "/api/v1/analytique/flux/cas?programmeId=" + programme + MARS);

        // Assert
        String contenu = reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/csv")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(contenu).contains("\"Patient\"").contains("\"P-").doesNotContain("Tremblay").doesNotContain(patient);
    }

    @Test
    void doitTaireLeFluxDUnIndicateurInconnu() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, resultat(UUID.randomUUID().toString()).replace("/indicateurs/", "/flux/indicateurs/")
                .replace("/resultat?", "?"));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitRespecterLaPorteeEtLeTenant() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[]", 1000);
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "analytique.lire");

        // Act
        ResultActions reponse = lire(ailleurs, resultat(indicateur));

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("analytique.installation.introuvable"));
        lire(ailleurs, "/api/v1/analytique/courbe?programmeId=" + programme + MARS).andExpect(jsonPath("$.ventilation", hasSize(0)));
        lire(Jetons.porteur(UUID.randomUUID(), "analytique.lire"), resultat(indicateur)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("analytique.indicateur.introuvable"));
        lire(Jetons.porteur(UUID.randomUUID(), "analytique.lire"), INDICATEURS).andExpect(jsonPath("$", hasSize(0)));
        lire(ailleurs, INDICATEURS + "/" + indicateur + "/resultat/ventilation?axe=MISSION" + MARS).andExpect(status().isNotFound());
        lire(Jetons.porteur(UUID.randomUUID(), "analytique.lire"), INDICATEURS + "/" + indicateur + "/resultat/ventilation?axe=MISSION" + MARS)
                .andExpect(status().isNotFound());
    }

    @Test
    void doitValiderLaSaisieEtRefuserUnePermissionManquante() throws Exception {
        // Arrange
        creer("sarm-1000", "[]", 1000);

        // Act
        ResultActions reponse = envoyer(administrateur, INDICATEURS, "{\"code\": \"sarm-1000\", \"libelles\": {\"fr-CA\": \"Doublon\"}, "
                + "\"formule\": " + formule("[]", 1000) + "}");

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("analytique.indicateur.code-deja-utilise"));
        envoyer(administrateur, INDICATEURS, "{}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs", hasSize(5)));
        envoyer(analyste, INDICATEURS, "{}").andExpect(status().isForbidden());
        envoyer(administrateur, INDICATEURS + "/" + UUID.randomUUID() + "/revision", "{}").andExpect(status().isNotFound());
        lire(analyste, INDICATEURS + "/" + UUID.randomUUID() + "/resultat?debut=2026-03-01").andExpect(status().isBadRequest());
        lire(Jetons.porteur(locataire, "surveillance.lire"), INDICATEURS).andExpect(status().isForbidden());
    }

    @Test
    void doitProposerLesValeursDesCataloguesDesignes() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, "/api/v1/analytique/parametres");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.programmes", hasSize(1))).andExpect(jsonPath("$.etats", hasSize(2)))
                .andExpect(jsonPath("$.typesExposition", hasSize(0))).andExpect(jsonPath("$.programmes[0].code").isString())
                .andExpect(jsonPath("$.etats[*].code", hasSize(2)));
    }

    @Test
    void doitVentilerParMedecinLesCasRattachesAuSejourEnCours() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        proprietaire().sql("UPDATE parcours.sejour SET medecin_systeme = 'CLINIBASE', medecin_code = 'M1', medecin_nom = 'Tremblay' "
                + "WHERE locataire_id = ?").param(locataire).update();

        // Act
        ResultActions reponse = lire(direction, ventilation(indicateur, "MEDECIN"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.axe").value("MEDECIN")).andExpect(jsonPath("$.nonAttribues").value(0))
                .andExpect(jsonPath("$.lignes", hasSize(1))).andExpect(jsonPath("$.lignes[0].nom").value("Tremblay"))
                .andExpect(jsonPath("$.lignes[0].numerateur").value(2)).andExpect(jsonPath("$.lignes[0].denominateur").value(22))
                .andExpect(jsonPath("$.lignes[0].valeur").value(90.91)).andExpect(jsonPath("$.global.numerateur").value(2));
    }

    @Test
    void doitVentilerParMissionSurToutesLesInstallationsDeLaPortee() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        String types = catalogue("type-installation");
        String ch = valeur(types, "CH");
        envoyer(administrateur, "/api/v1/installations/parametres", "{\"catalogueTypesInstallationId\": \"" + types + "\"}");
        proprietaire().sql("UPDATE organisation.installation SET type_installation_id = ? WHERE locataire_id = ?").param(UUID.fromString(ch))
                .param(locataire).update();

        // Act
        ResultActions reponse = lire(analyste, INDICATEURS + "/" + indicateur + "/resultat/ventilation?axe=MISSION" + MARS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.axe").value("MISSION")).andExpect(jsonPath("$.nonAttribues").value(0))
                .andExpect(jsonPath("$.global.installationId").doesNotExist()).andExpect(jsonPath("$.global.numerateur").value(2))
                .andExpect(jsonPath("$.lignes", hasSize(1))).andExpect(jsonPath("$.lignes[0].cle").value(ch))
                .andExpect(jsonPath("$.lignes[0].code").value("CH")).andExpect(jsonPath("$.lignes[0].denominateur").value(22))
                .andExpect(jsonPath("$.lignes[0].valeur").value(90.91));
    }

    @Test
    void doitVentilerParUniteDeSoinsOccupeeAuJourDuCas() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "UNITE"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.axe").value("UNITE")).andExpect(jsonPath("$.nonAttribues").value(0))
                .andExpect(jsonPath("$.lignes", hasSize(1))).andExpect(jsonPath("$.lignes[0].cle").value(unite()))
                .andExpect(jsonPath("$.lignes[0].code").value("URG")).andExpect(jsonPath("$.lignes[0].nom").value("Urgence"))
                .andExpect(jsonPath("$.lignes[0].numerateur").value(2)).andExpect(jsonPath("$.lignes[0].denominateur").value(22))
                .andExpect(jsonPath("$.lignes[0].valeur").value(90.91));
    }

    @Test
    void doitVentilerParClienteleAttribueeALUnite() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        String clienteles = catalogue("clientele");
        String pediatrie = valeur(clienteles, "PED");
        envoyer(administrateur, "/api/v1/installations/parametres/clienteles", "{\"catalogueClientelesId\": \"" + clienteles + "\"}")
                .andExpect(status().isNoContent());
        mvc.perform(put("/api/v1/installations/" + installation + "/unites/" + unite() + "/clientele")
                .header(HttpHeaders.AUTHORIZATION, administrateur).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clienteleId\": \"" + pediatrie + "\"}")).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "CLIENTELE"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.axe").value("CLIENTELE")).andExpect(jsonPath("$.nonAttribues").value(0))
                .andExpect(jsonPath("$.lignes", hasSize(1))).andExpect(jsonPath("$.lignes[0].cle").value(pediatrie))
                .andExpect(jsonPath("$.lignes[0].code").value("PED")).andExpect(jsonPath("$.lignes[0].numerateur").value(2))
                .andExpect(jsonPath("$.lignes[0].denominateur").value(22));
    }

    @Test
    void doitLaisserNonAttribuesLesCasDUneUniteSansClientele() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "CLIENTELE"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.lignes", hasSize(0))).andExpect(jsonPath("$.nonAttribues").value(2))
                .andExpect(jsonPath("$.global.denominateur").value(22));
    }

    @Test
    void doitVentilerParTrancheAgeDefinieParLeTenant() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        proprietaire().sql("UPDATE parcours.sejour SET age_admission = 70 WHERE locataire_id = ?").param(locataire).update();
        envoyer(administrateur, TRANCHES_AGE, "{\"bornes\": [0, 18, 65]}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "TRANCHE_AGE"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.axe").value("TRANCHE_AGE")).andExpect(jsonPath("$.nonAttribues").value(0))
                .andExpect(jsonPath("$.lignes", hasSize(1))).andExpect(jsonPath("$.lignes[0].code").value("65+"))
                .andExpect(jsonPath("$.lignes[0].cle").value("065")).andExpect(jsonPath("$.lignes[0].numerateur").value(2))
                .andExpect(jsonPath("$.lignes[0].denominateur").value(22));
    }

    @Test
    void doitRefuserLaVentilationParTrancheAgeAvantLaDefinitionDesTranches() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "TRANCHE_AGE"));

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("analytique.ventilation.tranches-age-non-definies"));
    }

    @Test
    void doitRelireLesTranchesAgeDefinies() throws Exception {
        // Arrange
        envoyer(administrateur, TRANCHES_AGE, "{\"bornes\": [0, 18, 65]}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(analyste, TRANCHES_AGE);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.bornes", hasSize(3))).andExpect(jsonPath("$.bornes[2]").value(65));
    }

    @Test
    void doitRefuserDesBornesInvalides() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, TRANCHES_AGE, "{\"bornes\": [18, 18]}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("bornes"))
                .andExpect(jsonPath("$.erreurs[0].code").value("analytique.tranches-age.bornes-invalides"));
    }

    @Test
    void doitReserverLaDefinitionDesTranchesAgeAuxAdministrateurs() throws Exception {
        // Act
        ResultActions reponse = envoyer(analyste, TRANCHES_AGE, "{\"bornes\": [0, 18, 65]}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitReserverLAxeMedecinASaPermission() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);

        // Act
        ResultActions reponse = lire(analyste, ventilation(indicateur, "MEDECIN"));

        // Assert
        reponse.andExpect(status().isForbidden());
        lire(analyste, ventilation(indicateur, "CHIRURGIEN")).andExpect(status().isForbidden());
        lire(analyste, ventilation(indicateur, "SPECIALITE")).andExpect(status().isOk()).andExpect(jsonPath("$.lignes", hasSize(0)))
                .andExpect(jsonPath("$.nonAttribues").value(2));
        lire(analyste, ventilation(indicateur, "TYPE_SOINS")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("axe"));
    }

    @Test
    void doitVentilerParPeriodeDUnExerciceEnregistre() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        String exercice = JsonPath.read(envoyer(administrateur, EXERCICES, exercice("2026-03-16")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.id");

        // Act
        ResultActions reponse = lire(analyste, INDICATEURS + "/" + indicateur + "/resultat/ventilation?installationId=" + installation
                + "&axe=PERIODE_FINANCIERE&exerciceId=" + exercice);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.lignes", hasSize(2))).andExpect(jsonPath("$.lignes[0].numerateur").value(1))
                .andExpect(jsonPath("$.lignes[1].numerateur").value(1)).andExpect(jsonPath("$.lignes[1].periode.numero").value(2))
                .andExpect(jsonPath("$.global.numerateur").value(2)).andExpect(jsonPath("$.global.debut").value("2025-04-01"));
        lire(analyste, EXERCICES).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].nom").value("2025-2026"));
    }

    @Test
    void doitCroiserLaVentilationParMedecinAvecLesPeriodesDeLExercice() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        proprietaire().sql("UPDATE parcours.sejour SET medecin_systeme = 'CLINIBASE', medecin_code = 'M1', medecin_nom = 'Tremblay' "
                + "WHERE locataire_id = ?").param(locataire).update();
        String exercice = exerciceEnregistre();

        // Act
        ResultActions reponse = lire(direction, croisement(indicateur, "MEDECIN", exercice));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.exercice.axe").value("MEDECIN"))
                .andExpect(jsonPath("$.exercice.lignes[0].numerateur").value(2)).andExpect(jsonPath("$.periodes", hasSize(2)))
                .andExpect(jsonPath("$.periodes[1].periode.numero").value(2))
                .andExpect(jsonPath("$.periodes[0].ventilation.lignes[0].nom").value("Tremblay"))
                .andExpect(jsonPath("$.periodes[0].ventilation.global.numerateur").value(1))
                .andExpect(jsonPath("$.periodes[1].ventilation.global.numerateur").value(1));
    }

    @Test
    void doitReserverLeCroisementParMedecinASaPermissionEtRefuserLaPeriodeCroiseeAvecElleMeme() throws Exception {
        // Arrange
        String indicateur = creer("sarm-1000", "[\"" + confirme + "\"]", 1000);
        String exercice = exerciceEnregistre();

        // Act
        ResultActions reponse = lire(analyste, croisement(indicateur, "MEDECIN", exercice));

        // Assert
        reponse.andExpect(status().isForbidden());
        lire(analyste, croisement(indicateur, "SPECIALITE", exercice)).andExpect(status().isOk())
                .andExpect(jsonPath("$.periodes", hasSize(2))).andExpect(jsonPath("$.exercice.nonAttribues").value(2));
        lire(analyste, croisement(indicateur, "PERIODE_FINANCIERE", exercice)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].code").value("analytique.ventilation.croisement-identique"));
        lire(analyste, croisement(indicateur, "SPECIALITE", UUID.randomUUID().toString())).andExpect(status().isNotFound());
    }

    @Test
    void doitProposerEtControlerLeCalendrierFinancier() throws Exception {
        // Act
        ResultActions reponse = lire(administrateur, EXERCICES + "/generation?strategie=TREIZE_PERIODES&debut=2026-04-01");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(13))).andExpect(jsonPath("$[12].fin").value("2027-03-31"));
        envoyer(administrateur, EXERCICES, exercice("2026-03-10")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("periodes[1].debut"));
        envoyer(analyste, EXERCICES, exercice("2026-03-16")).andExpect(status().isForbidden());
        lire(analyste, EXERCICES + "/generation?strategie=MENSUELLE&debut=2026-04-01").andExpect(status().isForbidden());
    }

    private String unite() {
        return proprietaire().sql("SELECT id::text FROM organisation.unite WHERE locataire_id = ?").param(locataire).query(String.class)
                .single();
    }

    private String creer(String code, String etats, int multiplicateur) throws Exception {
        return idCree(envoyer(administrateur, INDICATEURS, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"SARM nosocomial\"}, "
                + "\"formule\": " + formule(etats, multiplicateur) + "}"));
    }

    private String formule(String etats, int multiplicateur) {
        return "{\"programmeId\": \"" + programme + "\", \"etats\": " + etats + ", \"denominateur\": \"PATIENTS_JOURS\", "
                + "\"multiplicateur\": " + multiplicateur + "}";
    }

    private String ventilation(String indicateur, String axe) {
        return INDICATEURS + "/" + indicateur + "/resultat/ventilation?installationId=" + installation + MARS + "&axe=" + axe;
    }

    private String croisement(String indicateur, String axe, String exercice) {
        return INDICATEURS + "/" + indicateur + "/resultat/ventilation/periodes?installationId=" + installation + "&axe=" + axe
                + "&exerciceId=" + exercice;
    }

    private String exerciceEnregistre() throws Exception {
        return JsonPath.read(envoyer(administrateur, EXERCICES, exercice("2026-03-16")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    /** Exercice 2025-2026 en deux périodes, la seconde commençant au jour donné (le 16 mars : contiguës). */
    private static String exercice(String debutSeconde) {
        return "{\"nom\": \"2025-2026\", \"periodes\": [{\"debut\": \"2025-04-01\", \"fin\": \"2026-03-15\"}, {\"debut\": \""
                + debutSeconde + "\", \"fin\": \"2026-03-31\"}]}";
    }

    private String resultat(String indicateur) {
        return INDICATEURS + "/" + indicateur + "/resultat?installationId=" + installation + MARS;
    }

    private String exportCas(String format, boolean nominatif, String raison) {
        return "{\"programmeId\": \"" + programme + "\", \"debut\": \"2026-03-01\", \"fin\": \"2026-03-31\", \"format\": \"" + format
                + "\", \"nominatif\": " + nominatif + ", \"motif\": \"" + raison + "\"}";
    }

    /** Texte extrait d'un PDF, tel qu'un lecteur le copierait. */
    private static String textePdf(byte[] contenu) throws Exception {
        try (PDDocument pdf = Loader.loadPDF(contenu)) {
            return new PDFTextStripper().getText(pdf);
        }
    }

    private long journal() {
        return proprietaire().sql("SELECT count(*) FROM audit.consultation_sensible WHERE locataire_id = ?").param(locataire)
                .query(Long.class).single();
    }

    private String declarer(String debut) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/surveillance/cas", "{\"patientId\": \"" + patient + "\", \"programmeId\": \""
                + programme + "\", \"installationId\": \"" + installation + "\", \"debut\": \"" + debut + "\"}"));
    }

    private void confirmer(String cas) throws Exception {
        envoyer(administrateur, "/api/v1/surveillance/cas/" + cas + "/decisions", "{\"version\": 0, \"etatId\": \"" + confirme
                + "\", \"motifId\": \"" + motif + "\"}").andExpect(status().isNoContent());
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON)
                .content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
