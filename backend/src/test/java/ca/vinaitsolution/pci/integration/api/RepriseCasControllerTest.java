package ca.vinaitsolution.pci.integration.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-49 de bout en bout sur PostgreSQL : gabarit des cas (CA-1), reprise au gabarit visible aux cas du patient avec son origine
 * (CA-2, CA-4), fichier décrit (CA-3), rapport sans valeur du fichier (CA-5), relance sans doublon (CA-6), permission (CA-9) ; un
 * comportement par test.
 */
class RepriseCasControllerTest extends IntegrationPostgres {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String REPRISES = "/api/v1/integration/reprises";
    private static final String ENTETE = "identifiant,installation,programme,etat,debut\r\n";
    private static final String DOSSIER = "FICT85041299";
    /** Dates relatives au jour : la profondeur de deux ans est jugée sur l'horloge réelle de l'application (revue ST-49, M-1). */
    private static final LocalDate DEBUT = JourPlateforme.aujourdhui().minusMonths(3);
    private static final LocalDate AUTRE_DEBUT = DEBUT.minusMonths(2);
    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "integration.migrer", "referentiel.lire", "referentiel.administrer",
            "organisation.lire", "organisation.administrer", "patient.lire", "patient.creer", "surveillance.administrer",
            "surveillance.lire");
    private String patient;
    private String confirme;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer("/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}").andExpect(status().isCreated());
        idCree(envoyer("/api/v1/installations", "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        patient = idCree(envoyer("/api/v1/patients", "{\"nom\": \"Fictif\", \"prenom\": \"Reprise\", \"dateNaissance\": \"1985-04-12\", "
                + "\"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"" + DOSSIER + "\"}]}"));
        Catalogue programmes = catalogue("programme", "BACTERIEMIE-SARM", "BSARM");
        Catalogue etats = catalogue("etat-cas", "CONFIRME", "CONF");
        confirme = etats.valeur();
        envoyer("/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes.id() + "\"}")
                .andExpect(status().isNoContent());
        envoyer("/api/v1/surveillance/parametres/workflow/catalogues", "{\"catalogueEtatsId\": \"" + etats.id() + "\"}")
                .andExpect(status().isNoContent());
    }

    @Test
    void doitPublierLeGabaritDesCas() throws Exception {
        // Act
        ResultActions reponse = lire(pilote, REPRISES + "/cas/gabarit");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("gabarit-reprise-cas.csv")))
                .andExpect(content().string(startsWith(ENTETE)));
    }

    private Map<String, Object> gabaritDeDeuxCas() {
        return Map.of("contenu", ENTETE + DOSSIER + ",HULL,BSARM,CONF," + DEBUT + "\r\n" + DOSSIER + ",HULL,BSARM,CONF," + AUTRE_DEBUT + "\r\n",
                "typeIdentifiant", "NAM", "systemeSource", "SPI");
    }

    @Test
    void doitRapporterLaRepriseDesCasDuGabarit() throws Exception {
        // Act
        ResultActions reponse = reprendre(gabaritDeDeuxCas());

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.nature").value("CAS")).andExpect(jsonPath("$.lues").value(2))
                .andExpect(jsonPath("$.reprises").value(2)).andExpect(jsonPath("$.rejetees").value(0));
    }

    @Test
    void doitMontrerAuPatientLesCasReprisAvecLeurOrigine() throws Exception {
        // Arrange
        reprendre(gabaritDeDeuxCas());

        // Act
        ResultActions cas = lire(pilote, "/api/v1/surveillance/cas?patientId=" + patient);

        // Assert
        cas.andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.elements[0].reprisDe").value("SPI"))
                .andExpect(jsonPath("$.elements[0].etatId").value(confirme))
                .andExpect(jsonPath("$.elements[0].detection").doesNotExist());
    }

    @Test
    void doitRapporterLesLignesRejeteesSansValeurDuFichier() throws Exception {
        // Arrange
        String rapport = reprendre(Map.of("contenu", ENTETE + "H-999-SECRET,HULL,BSARM,CONF," + DEBUT + "\r\n" + DOSSIER
                + ",HULL,GRIPPE,CONF," + DEBUT + "\r\n", "typeIdentifiant", "NAM", "systemeSource", "SPI"))
                .andReturn().getResponse().getContentAsString();

        // Act
        ResultActions rejets = lire(pilote, REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets");

        // Assert
        rejets.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].code").value("integration.reprise.patient-introuvable"))
                .andExpect(jsonPath("$.elements[1].code").value("surveillance.reprise.programme-sans-correspondance"))
                .andExpect(content().string(not(containsString("H-999"))));
    }

    private Map<String, Object> unSeulCas() {
        return Map.of("contenu", ENTETE + DOSSIER + ",HULL,BSARM,CONF," + DEBUT + "\r\n", "typeIdentifiant", "NAM", "systemeSource", "SPI");
    }

    @Test
    void doitCompterLesDoublonsALaRelance() throws Exception {
        // Arrange
        reprendre(unSeulCas());

        // Act
        ResultActions relance = reprendre(unSeulCas());

        // Assert
        relance.andExpect(jsonPath("$.doublons").value(1)).andExpect(jsonPath("$.reprises").value(0));
    }

    @Test
    void doitNeCreerAucunDoublonDeCasALaRelance() throws Exception {
        // Arrange
        reprendre(unSeulCas());
        reprendre(unSeulCas());

        // Act
        ResultActions cas = lire(pilote, "/api/v1/surveillance/cas?patientId=" + patient);

        // Assert
        cas.andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitReprendreUnFichierDecritParLePilote() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("IDENTIFIANT", "nam", "INSTALLATION", "site",
                "PROGRAMME", "programme", "ETAT", "statut", "DEBUT", "depuis"), "formatDate", "dd/MM/yyyy");

        // Act
        ResultActions reponse = reprendre(Map.of("contenu", "statut;nam;site;programme;depuis\nCONF;" + DOSSIER + ";HULL;BSARM;" + DEBUT.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n",
                "typeIdentifiant", "NAM", "systemeSource", "SPI", "description", description));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.reprises").value(1));
    }

    /** CA-9 : chaque route de la reprise des cas exige {@code integration.migrer}. */
    @ParameterizedTest
    @CsvSource({"GET, /api/v1/integration/reprises/cas/gabarit", "POST, /api/v1/integration/reprises/cas"})
    void doitExigerLaPermissionDeMigrer(String methode, String chemin) throws Exception {
        // Act
        ResultActions reponse = mvc.perform(request(HttpMethod.valueOf(methode), chemin)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.lire", "surveillance.declarer"))
                .contentType(MediaType.APPLICATION_JSON).content("{}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private ResultActions reprendre(Map<String, Object> demande) throws Exception {
        return mvc.perform(post(REPRISES + "/cas").header(HttpHeaders.AUTHORIZATION, pilote)
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(demande)));
    }

    /** Catalogue créé et sa valeur unique. */
    private record Catalogue(String id, String valeur) {
    }

    /** Catalogue d'une valeur et sa correspondance depuis le système source SPI. */
    private Catalogue catalogue(String code, String valeurCode, String codeSource) throws Exception {
        String catalogue = idCree(envoyer(CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
        String valeur = idCree(envoyer(CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + valeurCode
                + "\", \"libelles\": {\"fr-CA\": \"" + valeurCode + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"SPI\", \"codeSource\": \"" + codeSource
                + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return new Catalogue(catalogue, valeur);
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions envoyer(String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, pilote).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
