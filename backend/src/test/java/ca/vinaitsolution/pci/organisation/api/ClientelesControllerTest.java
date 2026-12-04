package ca.vinaitsolution.pci.organisation.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-36 b de bout en bout sur PostgreSQL réel : désignation du catalogue des clientèles, clientèle d'une unité, retrait, refus d'une
 * valeur hors catalogue, isolation du tenant et permission d'administrer.
 */
class ClientelesControllerTest extends IntegrationPostgres {

    private static final String INSTALLATIONS = "/api/v1/installations";

    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "organisation.lire", "organisation.administrer");
    private final String referentiel = Jetons.porteur(locataire, "referentiel.administrer");

    @Test
    void doitRelireLeCatalogueDesClientelesDesigne() throws Exception {
        // Arrange
        String catalogue = catalogue();
        designer("\"" + catalogue + "\"").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/parametres").header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.catalogueClientelesId").value(catalogue))
                .andExpect(jsonPath("$.catalogueTypesInstallationId").doesNotExist());
    }

    @Test
    void doitAttribuerPuisRetirerLaClienteleDUneUnite() throws Exception {
        // Arrange
        String catalogue = catalogue();
        designer("\"" + catalogue + "\"").andExpect(status().isNoContent());
        String pediatrie = valeur(catalogue, "PED");
        String installation = idCree(mvc.perform(post(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"HGAT\", \"nom\": \"Hôpital\", \"activeDu\": \"2020-01-01\"}")));
        String unite = idCree(mvc.perform(post(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"PED\", \"nom\": \"Pédiatrie 2e\"}")));
        attribuer(installation, unite, "\"" + pediatrie + "\"", administrateur).andExpect(status().isNoContent());
        mvc.perform(get(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, administrateur))
                .andExpect(jsonPath("$[0].clienteleId").value(pediatrie));

        // Act
        ResultActions reponse = attribuer(installation, unite, "null", administrateur);

        // Assert
        reponse.andExpect(status().isNoContent());
        mvc.perform(get(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, administrateur))
                .andExpect(jsonPath("$[0].clienteleId").doesNotExist());
    }

    @Test
    void doitRefuserUneClienteleHorsDuCatalogueDesigne() throws Exception {
        // Arrange
        String installation = idCree(mvc.perform(post(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"HGAT\", \"nom\": \"Hôpital\", \"activeDu\": \"2020-01-01\"}")));
        String unite = idCree(mvc.perform(post(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"PED\", \"nom\": \"Pédiatrie 2e\"}")));

        // Act
        ResultActions reponse = attribuer(installation, unite, "\"" + UUID.randomUUID() + "\"", administrateur);

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("clienteleId"))
                .andExpect(jsonPath("$.erreurs[0].code").value("organisation.unite.clientele-inconnue"));
    }

    @Test
    void doitListerLesClientelesDuCatalogueDesigne() throws Exception {
        // Arrange
        String catalogue = catalogue();
        designer("\"" + catalogue + "\"").andExpect(status().isNoContent());
        String pediatrie = valeur(catalogue, "PED");

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/clienteles").header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(pediatrie)).andExpect(jsonPath("$[0].code").value("PED"))
                .andExpect(jsonPath("$[0].libelles.fr-CA").value("Pédiatrie")).andExpect(jsonPath("$[0].estEnVigueur").value(true));
    }

    @Test
    void doitIsolerLUniteDUnAutreTenant() throws Exception {
        // Arrange
        String installation = idCree(mvc.perform(post(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"HGAT\", \"nom\": \"Hôpital\", \"activeDu\": \"2020-01-01\"}")));
        String unite = idCree(mvc.perform(post(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"PED\", \"nom\": \"Pédiatrie 2e\"}")));
        String autre = Jetons.porteur(UUID.randomUUID(), "organisation.lire", "organisation.administrer");

        // Act
        ResultActions reponse = attribuer(installation, unite, "null", autre);

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitExigerLaPermissionDAdministrer() throws Exception {
        // Act
        ResultActions reponse = attribuer(UUID.randomUUID().toString(), UUID.randomUUID().toString(), "null",
                Jetons.porteur(locataire, "organisation.lire"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitExigerLaPermissionDAdministrerPourDesignerLesClienteles() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(post(INSTALLATIONS + "/parametres/clienteles")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "organisation.lire"))
                .contentType(MediaType.APPLICATION_JSON).content("{}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private String catalogue() throws Exception {
        return idCree(mvc.perform(post("/api/v1/referentiels/catalogues").header(HttpHeaders.AUTHORIZATION, referentiel)
                .contentType(MediaType.APPLICATION_JSON).content("{\"code\": \"clienteles\", \"libelles\": {\"fr-CA\": \"Clientèles\"}}")));
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(mvc.perform(post("/api/v1/referentiels/catalogues/" + catalogue + "/valeurs")
                .header(HttpHeaders.AUTHORIZATION, referentiel).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"Pédiatrie\"}, \"effetDu\": \"2020-01-01\"}")));
    }

    private ResultActions designer(String catalogue) throws Exception {
        return mvc.perform(post(INSTALLATIONS + "/parametres/clienteles").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"catalogueClientelesId\": " + catalogue + "}"));
    }

    private ResultActions attribuer(String installation, String unite, String clientele, String jeton) throws Exception {
        return mvc.perform(put(INSTALLATIONS + "/" + installation + "/unites/" + unite + "/clientele").header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON).content("{\"clienteleId\": " + clientele + "}"));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
