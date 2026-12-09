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
 * ST-48 de bout en bout sur PostgreSQL : gabarit des précautions (CA-1), reprise au gabarit visible au parcours du patient (CA-2,
 * CA-4), fichier décrit (CA-3), rapport sans valeur du fichier (CA-5), relance sans doublon (CA-6), permission (CA-8) ; un
 * comportement par test.
 */
class ReprisePrecautionsControllerTest extends IntegrationPostgres {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String REPRISES = "/api/v1/integration/reprises";
    private static final String ENTETE = "identifiant,installation,type,motif,debut,fin,motif_levee\r\n";
    /** Dates relatives au jour : la profondeur de deux ans est jugée sur l'horloge réelle de l'application (revue ST-49, M-1). */
    private static final LocalDate LEVEE = JourPlateforme.aujourdhui().minusMonths(3);
    private static final String DOSSIER = "FICT85041299";
    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "integration.migrer", "referentiel.lire", "referentiel.administrer",
            "organisation.lire", "organisation.administrer", "patient.lire", "patient.creer", "precaution.administrer", "precaution.lire");
    private String patient;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer("/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}").andExpect(status().isCreated());
        idCree(envoyer("/api/v1/installations", "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        patient = idCree(envoyer("/api/v1/patients", "{\"nom\": \"Fictif\", \"prenom\": \"Reprise\", \"dateNaissance\": \"1985-04-12\", "
                + "\"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"" + DOSSIER + "\"}]}"));
        String types = catalogue("type-precaution", "CONTACT", "ISO-C");
        String motifs = catalogue("motif-precaution", "SARM", "SARM");
        String levees = catalogue("motif-levee", "NEGATIVATION", "NEG");
        envoyer("/api/v1/precaution/parametres", "{\"catalogueTypesId\": \"" + types + "\", \"catalogueMotifsId\": \"" + motifs
                + "\", \"catalogueMotifsLeveeId\": \"" + levees + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitPublierLeGabaritDesPrecautions() throws Exception {
        // Act
        ResultActions reponse = lire(pilote, REPRISES + "/precautions/gabarit");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("gabarit-reprise-precautions.csv")))
                .andExpect(content().string(startsWith(ENTETE)));
    }

    private Map<String, Object> gabaritDeDeuxPrecautions() {
        return Map.of("contenu", ENTETE + DOSSIER + ",HULL,ISO-C,SARM,2025-03-14 08:30,,\r\n" + DOSSIER
                + ",HULL,ISO-C,SARM,2025-01-06 14:00," + LEVEE + " 09:00,NEG\r\n", "typeIdentifiant", "NAM", "systemeSource", "SPI");
    }

    @Test
    void doitRapporterLaRepriseDesPrecautionsDuGabarit() throws Exception {
        // Act
        ResultActions reponse = reprendre(gabaritDeDeuxPrecautions());

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.nature").value("PRECAUTION")).andExpect(jsonPath("$.lues").value(2))
                .andExpect(jsonPath("$.reprises").value(2)).andExpect(jsonPath("$.rejetees").value(0));
    }

    @Test
    void doitMontrerAuPatientLesPrecautionsReprises() throws Exception {
        // Arrange
        reprendre(gabaritDeDeuxPrecautions());

        // Act
        ResultActions precautions = lire(pilote, "/api/v1/patients/" + patient + "/precautions");

        // Assert
        precautions.andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.elements[0].debut").value("2025-03-14T08:30:00"));
    }

    @Test
    void doitRapporterLesLignesRejeteesSansValeurDuFichier() throws Exception {
        // Arrange
        String rapport = reprendre(Map.of("contenu", ENTETE + "H-999-SECRET,HULL,ISO-C,SARM,2025-03-14 08:30,,\r\n" + DOSSIER
                + ",GATINEAU,ISO-C,SARM,2025-03-14 08:30,,\r\n", "typeIdentifiant", "NAM", "systemeSource", "SPI"))
                .andReturn().getResponse().getContentAsString();

        // Act
        ResultActions rejets = lire(pilote, REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets");

        // Assert
        rejets.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].code").value("integration.reprise.patient-introuvable"))
                .andExpect(jsonPath("$.elements[1].code").value("precaution.reprise.installation-inconnue"))
                .andExpect(content().string(not(containsString("H-999"))));
    }

    private Map<String, Object> uneSeulePrecaution() {
        return Map.of("contenu", ENTETE + DOSSIER + ",HULL,ISO-C,SARM,2025-03-14 08:30,,\r\n", "typeIdentifiant", "NAM",
                "systemeSource", "SPI");
    }

    @Test
    void doitCompterLesDoublonsALaRelance() throws Exception {
        // Arrange
        reprendre(uneSeulePrecaution());

        // Act
        ResultActions relance = reprendre(uneSeulePrecaution());

        // Assert
        relance.andExpect(jsonPath("$.doublons").value(1)).andExpect(jsonPath("$.reprises").value(0));
    }

    @Test
    void doitAjouterChaqueRepriseDePrecautionsALHistorique() throws Exception {
        // Arrange
        reprendre(uneSeulePrecaution());
        reprendre(uneSeulePrecaution());

        // Act
        ResultActions historique = lire(pilote, REPRISES);

        // Assert
        historique.andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.elements[0].nature").value("PRECAUTION"));
    }

    @Test
    void doitNeCreerAucunDoublonDePrecautionALaRelance() throws Exception {
        // Arrange
        reprendre(uneSeulePrecaution());
        reprendre(uneSeulePrecaution());

        // Act
        ResultActions precautions = lire(pilote, "/api/v1/patients/" + patient + "/precautions");

        // Assert
        precautions.andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitReprendreUnFichierDecritParLePilote() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("IDENTIFIANT", "nam", "INSTALLATION", "site",
                "TYPE", "isolement", "MOTIF", "raison", "DEBUT", "depuis"), "formatDate", "dd/MM/yyyy");

        // Act
        ResultActions reponse = reprendre(Map.of("contenu", "isolement;nam;site;raison;depuis\nISO-C;" + DOSSIER + ";HULL;SARM;14/03/2025\n",
                "typeIdentifiant", "NAM", "systemeSource", "SPI", "description", description));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.reprises").value(1));
    }

    /** CA-8 : chaque route de la reprise des précautions exige {@code integration.migrer}. */
    @ParameterizedTest
    @CsvSource({"GET, /api/v1/integration/reprises/precautions/gabarit", "POST, /api/v1/integration/reprises/precautions"})
    void doitExigerLaPermissionDeMigrer(String methode, String chemin) throws Exception {
        // Act
        ResultActions reponse = mvc.perform(request(HttpMethod.valueOf(methode), chemin)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.lire", "precaution.gerer"))
                .contentType(MediaType.APPLICATION_JSON).content("{}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    /** ST-54, CA-4 : les notes et le prélèvement d'origine désignés accompagnent la précaution reprise, lue au dossier du patient. */
    @Test
    void doitMontrerLOrigineDUnePrecautionReprise() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ",", "colonnes", Map.of("IDENTIFIANT", "identifiant", "INSTALLATION",
                "installation", "TYPE", "type", "MOTIF", "motif", "DEBUT", "debut", "NOTES", "notes", "PRELEVEMENT", "preleve",
                "RESULTAT", "resultat"), "formatDate", "yyyy-MM-dd HH:mm");
        reprendre(Map.of("contenu", "identifiant,installation,type,motif,debut,notes,preleve,resultat\r\n" + DOSSIER
                + ",HULL,ISO-C,SARM,2025-03-14 08:30,\"Isolement\nprolongé\",2025-03-10,POSITIF\r\n", "typeIdentifiant", "NAM",
                "systemeSource", "SPI", "description", description)).andExpect(jsonPath("$.reprises").value(1));

        // Act
        ResultActions precautions = lire(pilote, "/api/v1/patients/" + patient + "/precautions");

        // Assert
        precautions.andExpect(jsonPath("$.elements[0].origine.notes").value("Isolement\nprolongé"))
                .andExpect(jsonPath("$.elements[0].origine.prelevementLe").value("2025-03-10"))
                .andExpect(jsonPath("$.elements[0].origine.resultat").value("POSITIF"));
    }

    private ResultActions reprendre(Map<String, Object> demande) throws Exception {
        return mvc.perform(post(REPRISES + "/precautions").header(HttpHeaders.AUTHORIZATION, pilote)
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(demande)));
    }

    /** Catalogue d'une valeur et sa correspondance depuis le système source SPI ; rend l'identifiant du catalogue. */
    private String catalogue(String code, String valeurCode, String codeSource) throws Exception {
        String catalogue = idCree(envoyer(CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
        String valeur = idCree(envoyer(CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + valeurCode
                + "\", \"libelles\": {\"fr-CA\": \"" + valeurCode + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"SPI\", \"codeSource\": \"" + codeSource
                + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return catalogue;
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
