package ca.vinaitsolution.pci.exposition.api;

import ca.vinaitsolution.pci.integration.doublure.ActesFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static ca.vinaitsolution.pci.integration.doublure.ActesFabrique.MOMENT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-46 de bout en bout sur PostgreSQL réel : un {@code BAR^P12} du bloc opératoire (GIC) reçu par le connecteur devient une exposition
 * « intervention » du patient, de provenance « interface », avec chirurgien et type de chirurgie (CA-1, CA-2) ; le même acte reçu de
 * nouveau reste sans effet (CA-3) ; un code sans correspondance ne crée rien (CA-4).
 */
class ReceptionActesControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String RECEPTION = "/api/v1/integration/connecteurs/GIC-HULL/messages";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "exposition.administrer");
    private final String conseillere = Jetons.porteur(locataire, "exposition.lire");
    private final String moteur = Jetons.porteur(locataire, "integration.recevoir");
    private String intervention;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        String installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"GIC-HULL\", \"nom\": \"Bloc opératoire\", "
                + "\"systemeSource\": \"GIC\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        String types = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"types-exposition\", \"libelles\": {\"fr-CA\": \"Types\"}}"));
        intervention = correspondance(types, "INTERVENTION", "1VA53LA");
        envoyer(administrateur, "/api/v1/expositions/parametres/catalogue", "{\"catalogueTypesId\": \"" + types + "\"}")
                .andExpect(status().isNoContent());
        String chirurgiens = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"chirurgiens\", \"libelles\": {\"fr-CA\": \"Chirurgiens\"}}"));
        envoyer(administrateur, "/api/v1/referentiels/designations", "{\"role\": \"exposition.chirurgien\", \"catalogueId\": \""
                + chirurgiens + "\"}").andExpect(status().is2xxSuccessful());
        correspondance(chirurgiens, "C100", "CH-12");
    }

    @Test
    void doitCreerLExpositionInterventionDuPatientALaReceptionDesActes() throws Exception {
        // Act
        ResultActions reponse = recevoir(ActesFabrique.message("P12", "BAR-1", ActesFabrique.pr1("1VA53LA", MOMENT, "CH-12^Lavoie")));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("TRAITE"));
        lire(expositions()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].typeId").value(intervention))
                .andExpect(jsonPath("$.elements[0].provenance").value("INTERFACE"))
                .andExpect(jsonPath("$.elements[0].debut").value("2026-11-02T08:30:00"))
                .andExpect(jsonPath("$.elements[0].declarePar").value("hl7:GIC"))
                .andExpect(jsonPath("$.elements[0].precisions.chirurgienCode").value("C100"))
                .andExpect(jsonPath("$.elements[0].precisions.typeChirurgie").value("1VA53LA"));
    }

    @Test
    void doitLaisserSansEffetLeMemeActeRecuDeNouveau() throws Exception {
        // Arrange
        recevoir(ActesFabrique.message("P12", "BAR-1", ActesFabrique.pr1("1VA53LA", MOMENT, ""))).andExpect(status().isOk());

        // Act
        ResultActions reponse = recevoir(ActesFabrique.message("P12", "BAR-2", ActesFabrique.pr1("1VA53LA", MOMENT, "")));

        // Assert
        reponse.andExpect(jsonPath("$.statut").value("SANS_EFFET"));
        lire(expositions()).andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitNeRienCreerPourUnCodeSansCorrespondance() throws Exception {
        // Act
        ResultActions reponse = recevoir(ActesFabrique.message("P12", "BAR-3", ActesFabrique.pr1("9ZZ99ZZ", MOMENT, "")));

        // Assert
        reponse.andExpect(jsonPath("$.statut").value("SANS_EFFET"));
        lire(expositions()).andExpect(jsonPath("$.total").value(0));
    }

    private String expositions() {
        String patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        return "/api/v1/patients/" + patient + "/expositions";
    }

    private String correspondance(String catalogue, String code, String codeSource) throws Exception {
        String valeur = idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\", \"en-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"GIC\", \"codeSource\": \""
                + codeSource + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return valeur;
    }

    private ResultActions recevoir(String contenu) throws Exception {
        return mvc.perform(post(RECEPTION).header(HttpHeaders.AUTHORIZATION, moteur).contentType(MediaType.TEXT_PLAIN).content(contenu));
    }

    private ResultActions lire(String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, conseillere));
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
