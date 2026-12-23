package ca.vinaitsolution.pci.configuration.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MT-06 b de bout en bout sur PostgreSQL réel, depuis le module qui publie l'API : création, lecture des champs rendus,
 * brouillon puis publication par une autre personne, champ nul refusé à la frontière (400).
 */
class FormulaireControllerTest extends IntegrationPostgres {

    private static final String FORMULAIRES = "/api/v1/configuration/formulaires";
    private static final String FORMULAIRE = "{\"code\": \"iso\", \"libelles\": {\"fr-CA\": \"Infection de site opératoire\"}, "
            + "\"champs\": [{\"code\": \"note\", \"libelles\": {\"fr-CA\": \"Note\"}, \"type\": \"TEXTE\", \"longueurMaximale\": 120}, "
            + "{\"code\": \"delai\", \"libelles\": {\"fr-CA\": \"Délai\"}, \"type\": \"NOMBRE\", \"estObligatoire\": true, "
            + "\"minimum\": 0, \"maximum\": 90}]}";

    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "configuration.administrer", "configuration.formulaire.publier");
    private final String approbatrice = Jetons.porteur(locataire, "configuration.formulaire.publier");

    @Test
    void doitRendreLesChampsDuFormulaireCree() throws Exception {
        // Arrange
        envoyer(administrateur, FORMULAIRES, FORMULAIRE).andExpect(status().isCreated());

        // Act
        ResultActions reponse = mvc.perform(get(FORMULAIRES).header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].code").value("iso"))
                .andExpect(jsonPath("$[0].libelles['fr-CA']").value("Infection de site opératoire"))
                .andExpect(jsonPath("$[0].versions[0].numero").value(1))
                .andExpect(jsonPath("$[0].versions[0].redigePar").exists())
                .andExpect(jsonPath("$[0].versions[0].champs[0].code").value("note"))
                .andExpect(jsonPath("$[0].versions[0].champs[0].type").value("TEXTE"))
                .andExpect(jsonPath("$[0].versions[0].champs[0].estObligatoire").value(false))
                .andExpect(jsonPath("$[0].versions[0].champs[0].longueurMaximale").value(120))
                .andExpect(jsonPath("$[0].versions[0].champs[1].libelles['fr-CA']").value("Délai"))
                .andExpect(jsonPath("$[0].versions[0].champs[1].estObligatoire").value(true))
                .andExpect(jsonPath("$[0].versions[0].champs[1].minimum").value(0))
                .andExpect(jsonPath("$[0].versions[0].champs[1].maximum").value(90));
    }

    @Test
    void doitPublierLeBrouillonRedigeParUneAutrePersonne() throws Exception {
        // Arrange
        String formulaire = idCree(envoyer(administrateur, FORMULAIRES, FORMULAIRE));
        envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}").andExpect(status().isNoContent());
        envoyer(administrateur, FORMULAIRES + "/" + formulaire + "/brouillon", "{\"champs\": [{\"code\": \"site\", \"libelles\": "
                + "{\"fr-CA\": \"Site\"}, \"type\": \"TEXTE\"}]}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}");

        // Assert
        reponse.andExpect(status().isNoContent());
        mvc.perform(get(FORMULAIRES).header(HttpHeaders.AUTHORIZATION, administrateur))
                .andExpect(jsonPath("$[0].versions", hasSize(2)))
                .andExpect(jsonPath("$[0].versions[1].numero").value(2))
                .andExpect(jsonPath("$[0].versions[1].publiePar").exists())
                .andExpect(jsonPath("$[0].versions[1].champs", hasSize(1)))
                .andExpect(jsonPath("$[0].versions[1].champs[0].code").value("site"));
    }

    @Test
    void doitRefuserUnChampAbsentDuFormulaire() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, FORMULAIRES, "{\"code\": \"iso\", \"libelles\": {\"fr-CA\": \"ISO\"}, "
                + "\"champs\": [null]}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("commun.validation.invalide"));
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
