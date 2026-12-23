package ca.vinaitsolution.pci.precaution.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** ST-04 (précautions) de bout en bout sur PostgreSQL réel : critères CA-2, CA-4, CA-6, CA-7 et CA-T de la fiche. */
class PrecautionControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String PARAMETRES = "/api/v1/precaution/parametres";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "precaution.lire", "precaution.gerer",
            "precaution.administrer", "referentiel.lire", "referentiel.administrer", "organisation.lire",
            "organisation.administrer", "patient.lire", "patient.creer");
    private String hull;
    private String patient;
    private String types;
    private String motifs;
    private String levees;
    private String contact;
    private String colonisation;
    private String negativation;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        hull = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        patient = idCree(envoyer(administrateur, "/api/v1/patients", "{\"nom\": \"Tremblay\", \"prenom\": \"Jeanne\", "
                + "\"dateNaissance\": \"1985-04-12\", \"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"TREJ85041299\"}]}"));
        types = catalogue("type-precaution");
        motifs = catalogue("motif-precaution");
        levees = catalogue("motif-levee");
        contact = valeur(types, "CONTACT");
        colonisation = valeur(motifs, "COLONISATION");
        negativation = valeur(levees, "NEGATIVATION");
        envoyer(administrateur, PARAMETRES, "{\"catalogueTypesId\": \"" + types + "\", \"catalogueMotifsId\": \"" + motifs
                + "\", \"catalogueMotifsLeveeId\": \"" + levees + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitLireLesDesignationsEtLesValeursProposees() throws Exception {
        // Act
        ResultActions reponse = lire(administrateur, PARAMETRES);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.catalogueTypesId").value(types))
                .andExpect(jsonPath("$.catalogueMotifsLeveeId").value(levees)).andExpect(jsonPath("$.catalogues[0].code").isString())
                .andExpect(jsonPath("$.types[0].id").value(contact))
                .andExpect(jsonPath("$.types[0].estEnVigueur").value(true))
                .andExpect(jsonPath("$.motifsLevee[0].code").value("NEGATIVATION"))
                .andExpect(jsonPath("$.catalogues", hasSize(3)));
    }

    @Test
    void doitRefuserLeCatalogueDUnAutreTenant() throws Exception {
        // Arrange
        String voisin = Jetons.porteur(UUID.randomUUID(), "referentiel.administrer");
        String etranger = idCree(envoyer(voisin, CATALOGUES, "{\"code\": \"etranger\", \"libelles\": {\"fr-CA\": \"E\"}}"));

        // Act
        ResultActions reponse = envoyer(administrateur, PARAMETRES, "{\"catalogueTypesId\": \"" + etranger + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("catalogueTypesId"))
                .andExpect(jsonPath("$.erreurs[0].code").value("precaution.parametres.catalogue-inconnu"));
    }

    @Test
    void doitDeclarerPuisListerLaPrecaution() throws Exception {
        // Arrange
        ResultActions creation = declarer(administrateur, hull);

        // Act
        ResultActions reponse = lire(administrateur, precautions());

        // Assert
        creation.andExpect(status().isCreated()).andExpect(header().string("Location", containsString(precautions() + "/")));
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].installationId").value(hull))
                .andExpect(jsonPath("$.elements[0].typeId").value(contact))
                .andExpect(jsonPath("$.elements[0].motifId").value(colonisation))
                .andExpect(jsonPath("$.elements[0].debut").value("2026-11-02T09:00:00"))
                .andExpect(jsonPath("$.elements[0].fin").doesNotExist());
    }

    @Test
    void doitExigerLeMotifDeLevee() throws Exception {
        // Arrange
        String precaution = idCree(declarer(administrateur, hull));

        // Act
        ResultActions reponse = envoyer(administrateur, precautions() + "/" + precaution + "/levee",
                "{\"fin\": \"2026-11-05T10:00:00\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("motifLevee"))
                .andExpect(jsonPath("$.erreurs[0].code").value("precaution.motif-levee-requis"));
    }

    @Test
    void doitLeverUneFoisPuisRefuserUneSecondeLevee() throws Exception {
        // Arrange
        String precaution = idCree(declarer(administrateur, hull));
        lever(precaution).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lever(precaution);

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("precaution.deja-levee"));
        lire(administrateur, precautions()).andExpect(jsonPath("$.elements[0].fin").value("2026-11-05T10:00:00"))
                .andExpect(jsonPath("$.elements[0].motifLeveeId").value(negativation));
    }

    @Test
    void doitLimiterLaListeEtLaDeclarationALaPorteeDeLUtilisateur() throws Exception {
        // Arrange
        declarer(administrateur, hull);
        String gatineau = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"GAT\", \"nom\": \"Hôpital de Gatineau\", \"activeDu\": \"2020-01-01\"}"));
        String limite = Jetons.porteurLimite(locataire, UUID.fromString(gatineau), "precaution.lire", "precaution.gerer");

        // Act
        ResultActions reponse = lire(limite, precautions());

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        declarer(limite, hull).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].code").value("precaution.installation-inconnue"));
        declarer(limite, gatineau).andExpect(status().isCreated());
    }

    @Test
    void doitIsolerLesPrecautionsDeChaqueTenant() throws Exception {
        // Arrange
        String precaution = idCree(declarer(administrateur, hull));
        String voisin = Jetons.porteur(UUID.randomUUID(), "precaution.lire", "precaution.gerer");

        // Act
        ResultActions reponse = lire(voisin, precautions());

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("precaution.patient-introuvable"));
        envoyer(voisin, precautions() + "/" + precaution + "/levee", "{\"fin\": \"2026-11-05T10:00:00\", \"motifLevee\": \""
                + negativation + "\"}").andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserUnPatientInconnu() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, "/api/v1/patients/" + UUID.randomUUID() + "/precautions",
                corpsDeclaration(hull));

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("precaution.patient-introuvable"));
    }

    @Test
    void doitReserverLaDeclarationALaGestionDesPrecautions() throws Exception {
        // Act
        ResultActions reponse = declarer(Jetons.porteur(locataire, "precaution.lire"), hull);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitReserverLaDesignationALAdministrateur() throws Exception {
        // Act
        ResultActions reponse = envoyer(Jetons.porteur(locataire, "precaution.lire", "precaution.gerer"), PARAMETRES, "{}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private String precautions() {
        return "/api/v1/patients/" + patient + "/precautions";
    }

    private ResultActions declarer(String jeton, String installation) throws Exception {
        return envoyer(jeton, precautions(), corpsDeclaration(installation));
    }

    private String corpsDeclaration(String installation) {
        return "{\"installationId\": \"" + installation + "\", \"typeId\": \"" + contact + "\", \"motifId\": \"" + colonisation
                + "\", \"debut\": \"2026-11-02T09:00:00\"}";
    }

    private ResultActions lever(String precaution) throws Exception {
        return envoyer(administrateur, precautions() + "/" + precaution + "/levee", "{\"fin\": \"2026-11-05T10:00:00\", "
                + "\"motifLevee\": \"" + negativation + "\"}");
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
