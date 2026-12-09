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
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-50 de bout en bout sur PostgreSQL : gabarit des éclosions (CA-1), reprise au gabarit visible au registre et sur la fiche avec
 * son origine (CA-2, CA-4), fichier décrit (CA-3), rapport par numéro et code (CA-5), relance sans doublon (CA-6), permission (CA-9) ;
 * un comportement par test.
 */
class RepriseEclosionsControllerTest extends IntegrationPostgres {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String REPRISES = "/api/v1/integration/reprises";
    private static final String ENTETE = "numero,installations,categorie,agent,mesures,debut,cloture\r\n";
    /** Dates relatives au jour : la profondeur de deux ans est jugée sur l'horloge réelle de l'application (revue ST-49, M-1). */
    private static final LocalDate DEBUT = JourPlateforme.aujourdhui().minusMonths(3);
    private static final LocalDate CLOTURE = DEBUT.plusDays(20);
    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "integration.migrer", "referentiel.lire", "referentiel.administrer",
            "organisation.lire", "organisation.administrer", "eclosion.administrer", "eclosion.lire");

    @BeforeEach
    void configurerLeTenant() throws Exception {
        idCree(envoyer("/api/v1/installations", "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        envoyer("/api/v1/eclosions/parametres/catalogues", "{\"catalogueCategoriesId\": \"" + catalogue("categorie-eclosion", "COURTE")
                + "\", \"catalogueAgentsId\": \"" + catalogue("agent-eclosion", "NORO") + "\", \"catalogueMesuresId\": \""
                + catalogue("mesure-eclosion", "ISOL") + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitPublierLeGabaritDesEclosions() throws Exception {
        // Act
        ResultActions reponse = lire(REPRISES + "/eclosions/gabarit");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("gabarit-reprise-eclosions.csv")))
                .andExpect(content().string(startsWith(ENTETE)));
    }

    private Map<String, Object> gabaritDeDeuxEclosions() {
        return Map.of("contenu", ENTETE + "SPI-001,HULL,COURTE,NORO,ISOL," + DEBUT + "," + CLOTURE + "\r\nSPI-002,HULL,COURTE,,,"
                + DEBUT.plusDays(30) + ",\r\n", "systemeSource", "SPI");
    }

    @Test
    void doitRapporterLaRepriseDesEclosionsDuGabarit() throws Exception {
        // Act
        ResultActions reponse = reprendre(gabaritDeDeuxEclosions());

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.nature").value("ECLOSION")).andExpect(jsonPath("$.lues").value(2))
                .andExpect(jsonPath("$.reprises").value(2)).andExpect(jsonPath("$.rejetees").value(0));
    }

    @Test
    void doitMontrerLaFicheDeLEclosionRepriseAvecSonOrigine() throws Exception {
        // Arrange
        reprendre(gabaritDeDeuxEclosions());
        String registre = lire("/api/v1/eclosions").andReturn().getResponse().getContentAsString();
        String cloturee = JsonPath.read(registre, "$.elements[1].id");

        // Act
        ResultActions fiche = lire("/api/v1/eclosions/" + cloturee);

        // Assert
        fiche.andExpect(status().isOk()).andExpect(jsonPath("$.reprisDe").value("SPI"))
                .andExpect(jsonPath("$.eclosion.numero").value("SPI-001")).andExpect(jsonPath("$.eclosion.fin").value(CLOTURE.toString()))
                .andExpect(jsonPath("$.mesures.length()").value(1)).andExpect(jsonPath("$.cas.length()").value(0))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void doitRapporterLesLignesRejeteesParLeurCode() throws Exception {
        // Arrange
        String rapport = reprendre(Map.of("contenu", ENTETE + "SPI-003,INCONNUE,COURTE,,," + DEBUT + ",\r\nSPI-004,HULL,GRIPPE,,," + DEBUT
                + ",\r\n", "systemeSource", "SPI")).andReturn().getResponse().getContentAsString();

        // Act
        ResultActions rejets = lire(REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets");

        // Assert
        rejets.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].code").value("eclosion.reprise.installation-inconnue"))
                .andExpect(jsonPath("$.elements[1].code").value("eclosion.reprise.categorie-sans-correspondance"));
    }

    private Map<String, Object> uneSeuleEclosion() {
        return Map.of("contenu", ENTETE + "SPI-005,HULL,COURTE,,," + DEBUT + ",\r\n", "systemeSource", "SPI");
    }

    @Test
    void doitCompterLesDoublonsALaRelance() throws Exception {
        // Arrange
        reprendre(uneSeuleEclosion());

        // Act
        ResultActions relance = reprendre(uneSeuleEclosion());

        // Assert
        relance.andExpect(jsonPath("$.doublons").value(1)).andExpect(jsonPath("$.reprises").value(0));
    }

    @Test
    void doitNeCreerAucunDoublonDEclosionALaRelance() throws Exception {
        // Arrange
        reprendre(uneSeuleEclosion());
        reprendre(uneSeuleEclosion());

        // Act
        ResultActions registre = lire("/api/v1/eclosions");

        // Assert
        registre.andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitReprendreUnFichierDecritParLePilote() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("NUMERO", "no", "INSTALLATIONS", "sites",
                "CATEGORIE", "cat", "DEBUT", "depuis"), "formatDate", "dd/MM/yyyy");

        // Act
        ResultActions reponse = reprendre(Map.of("contenu", "cat;no;sites;depuis\nCOURTE;SPI-006;HULL;"
                + DEBUT.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n", "systemeSource", "SPI", "description", description));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.reprises").value(1));
    }

    /** CA-9 : chaque route de la reprise des éclosions exige {@code integration.migrer}. */
    @ParameterizedTest
    @CsvSource({"GET, /api/v1/integration/reprises/eclosions/gabarit", "POST, /api/v1/integration/reprises/eclosions"})
    void doitExigerLaPermissionDeMigrer(String methode, String chemin) throws Exception {
        // Act
        ResultActions reponse = mvc.perform(request(HttpMethod.valueOf(methode), chemin)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.lire", "eclosion.gerer"))
                .contentType(MediaType.APPLICATION_JSON).content("{}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private ResultActions reprendre(Map<String, Object> demande) throws Exception {
        return mvc.perform(post(REPRISES + "/eclosions").header(HttpHeaders.AUTHORIZATION, pilote)
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(demande)));
    }

    /** Catalogue d'une valeur et sa correspondance depuis le système source SPI. */
    private String catalogue(String code, String codeSource) throws Exception {
        String catalogue = idCree(envoyer(CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
        String valeur = idCree(envoyer(CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + codeSource
                + "\", \"libelles\": {\"fr-CA\": \"" + codeSource + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"SPI\", \"codeSource\": \"" + codeSource
                + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return catalogue;
    }

    private ResultActions lire(String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, pilote));
    }

    private ResultActions envoyer(String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, pilote).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
