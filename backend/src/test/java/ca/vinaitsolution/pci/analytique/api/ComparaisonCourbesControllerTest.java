package ca.vinaitsolution.pci.analytique.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-35 de bout en bout sur PostgreSQL réel : la courbe d'un programme et celle de l'année précédente alignées par rang (R-1), une
 * courbe par installation (R-4), portée, permission et tenant (R-5, R-7), refus par champ (R-3).
 */
class ComparaisonCourbesControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String COMPARAISON = "/api/v1/analytique/courbe/comparaison";
    private static final String MARS = "&debut=2026-03-01&fin=2026-03-14&granularite=SEMAINE";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "surveillance.lire", "surveillance.administrer", "surveillance.declarer", "surveillance.valider");
    private final String analyste = Jetons.porteur(locataire, "analytique.lire");
    private String hull;
    private String gatineau;
    private String patient;
    private String programme;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        hull = installation("HULL", "Hôpital de Hull");
        gatineau = installation("GAT", "Hôpital de Gatineau");
        idCree(envoyer(administrateur, "/api/v1/installations/" + hull + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + hull + "\", \"typeDossier\": \"DOSSIER\"}"));
        mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.recevoir"))
                .contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202603100800")))
                .andExpect(jsonPath("$.statut").value("TRAITE"));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String programmes = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"programme\", \"libelles\": {\"fr-CA\": \"programme\"}}"));
        programme = idCree(envoyer(administrateur, CATALOGUES + "/" + programmes + "/valeurs", "{\"code\": \"SARM\", \"libelles\": "
                + "{\"fr-CA\": \"SARM\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        declarer("2026-03-02", hull);
        declarer("2026-03-09", gatineau);
        declarer("2025-03-01", hull);
        declarer("2025-03-03", hull);
    }

    @Test
    void doitSuperposerLaCourbeDeLAnneePrecedenteAligneeParRang() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, COMPARAISON + "?mode=ANNEE_PRECEDENTE&programmeId=" + programme + "&installationId=" + hull
                + MARS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("ANNEE_PRECEDENTE")).andExpect(jsonPath("$.series", hasSize(2)))
                .andExpect(jsonPath("$.series[0].installationId").value(hull)).andExpect(jsonPath("$.series[0].debut").value("2026-03-01"))
                .andExpect(jsonPath("$.series[0].points[0].cas").value(1)).andExpect(jsonPath("$.series[0].points[1].cas").value(0))
                .andExpect(jsonPath("$.series[1].debut").value("2025-03-01")).andExpect(jsonPath("$.series[1].fin").value("2025-03-14"))
                .andExpect(jsonPath("$.series[1].points", hasSize(2))).andExpect(jsonPath("$.series[1].points[0].cas").value(2));
    }

    @Test
    void doitTracerUneCourbeParInstallation() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, COMPARAISON + "?mode=INSTALLATIONS&programmeId=" + programme + "&installationId=" + gatineau
                + "&installationId=" + hull + MARS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.series", hasSize(2)))
                .andExpect(jsonPath("$.series[0].installationId").value(gatineau)).andExpect(jsonPath("$.series[0].points[1].cas").value(1))
                .andExpect(jsonPath("$.series[1].installationId").value(hull)).andExpect(jsonPath("$.series[1].points[0].cas").value(1));
    }

    @Test
    void doitComparerToutLaPorteeALAnneePrecedenteSansInstallation() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, COMPARAISON + "?mode=ANNEE_PRECEDENTE&programmeId=" + programme + MARS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.series[0].installationId").value(nullValue()))
                .andExpect(jsonPath("$.series[0].points[1].cas").value(1)).andExpect(jsonPath("$.series[1].points[0].cas").value(2));
    }

    @Test
    void doitRefuserUneInstallationHorsPortee() throws Exception {
        // Arrange
        String limite = Jetons.porteurLimite(locataire, UUID.fromString(hull), "analytique.lire");

        // Act
        ResultActions reponse = lire(limite, COMPARAISON + "?mode=INSTALLATIONS&programmeId=" + programme + "&installationId=" + hull
                + "&installationId=" + gatineau + MARS);

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("analytique.installation.introuvable"));
    }

    @Test
    void doitRefuserPlusieursInstallationsPourLAnneePrecedente() throws Exception {
        // Act
        ResultActions reponse = lire(analyste, COMPARAISON + "?mode=ANNEE_PRECEDENTE&programmeId=" + programme + "&installationId=" + hull
                + "&installationId=" + gatineau + MARS);

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("installationId"))
                .andExpect(jsonPath("$.erreurs[0].code").value("analytique.comparaison.installation-unique"));
    }

    @Test
    void doitExigerLaPermissionDeLecture() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "surveillance.lire"), COMPARAISON + "?mode=ANNEE_PRECEDENTE&programmeId="
                + programme + MARS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitIsolerLeTenant() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "analytique.lire"), COMPARAISON + "?mode=ANNEE_PRECEDENTE&programmeId="
                + programme + MARS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.series[0].points[0].cas").value(0))
                .andExpect(jsonPath("$.series[1].points[0].cas").value(0));
    }

    private String installation(String code, String nom) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/installations", "{\"code\": \"" + code + "\", \"nom\": \"" + nom
                + "\", \"activeDu\": \"2020-01-01\"}"));
    }

    private void declarer(String debut, String installation) throws Exception {
        idCree(envoyer(administrateur, "/api/v1/surveillance/cas", "{\"patientId\": \"" + patient + "\", \"programmeId\": \""
                + programme + "\", \"installationId\": \"" + installation + "\", \"debut\": \"" + debut + "\"}"));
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
