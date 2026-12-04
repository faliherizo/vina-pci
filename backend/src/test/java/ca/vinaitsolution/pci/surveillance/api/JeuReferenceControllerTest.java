package ca.vinaitsolution.pci.surveillance.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-31 de bout en bout sur PostgreSQL réel, avec le jeu d'exemple livré (révision exemple-2026-12) : comparaison aux catalogues
 * du tenant, import en brouillons de l'éditeur, approbation par la publication existante, idempotence, permissions, isolation.
 */
class JeuReferenceControllerTest extends IntegrationPostgres {

    private static final String JEU = "/api/v1/surveillance/jeu-reference";
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer",
            "laboratoire.lire", "laboratoire.administrer", "surveillance.lire", "surveillance.administrer");
    private final String approbatrice = Jetons.porteur(locataire, "surveillance.lire", "surveillance.approuver");
    private final String lectrice = Jetons.porteur(locataire, "surveillance.lire");

    @BeforeEach
    void configurerLeTenant() throws Exception {
        String specimens = catalogue("type-specimen", List.of("HEMOCULTURE"));
        String organismes = catalogue("organisme", List.of("SARM", "CDIFF"));
        envoyer(administrateur, "/api/v1/laboratoire/parametres", "{\"catalogueSpecimensId\": \"" + specimens
                + "\", \"catalogueOrganismesId\": \"" + organismes + "\", \"codesObservationOrganisme\": [\"11475-1\"]}");
        String programmes = catalogue("programme", List.of("BACTERIEMIES", "DACD"));
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
    }

    @Test
    void doitComparerLeJeuAuxCataloguesDuTenant() throws Exception {
        // Act
        ResultActions reponse = lire(lectrice, JEU);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.revision").value("exemple-2026-12"))
                .andExpect(jsonPath("$.definitions[0].code").value("bacteriemie-sarm-nosocomiale"))
                .andExpect(jsonPath("$.definitions[0].etat").value("NOUVELLE"))
                .andExpect(jsonPath("$.definitions[1].etat").value("NOUVELLE"))
                .andExpect(jsonPath("$.definitions[2].etat").value("A_COMPLETER"))
                .andExpect(jsonPath("$.definitions[2].manquants[0]").value("programme:BMR"))
                .andExpect(jsonPath("$.definitions[2].manquants[1]").value("ORGANISME:ERV"));
    }

    @Test
    void doitImporterLesDefinitionsCompletesEnBrouillonsDeLEditeur() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, JEU + "/import", "");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.brouillons").value(2));
        lire(lectrice, "/api/v1/surveillance/definitions").andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.code == 'dacd-nosocomiale')].versions[0].auteur").value("editeur:inspq:exemple-2026-12"));
        lire(lectrice, JEU).andExpect(jsonPath("$.definitions[0].etat").value("A_JOUR"))
                .andExpect(jsonPath("$.definitions[1].etat").value("A_JOUR"));
    }

    @Test
    void doitNeRienImporterUneSecondeFois() throws Exception {
        // Arrange
        envoyer(administrateur, JEU + "/import", "").andExpect(status().isOk());

        // Act
        ResultActions reponse = envoyer(administrateur, JEU + "/import", "");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.brouillons").value(0));
    }

    @Test
    void doitFaireApprouverLeBrouillonImporteParLaPublication() throws Exception {
        // Arrange
        envoyer(administrateur, JEU + "/import", "").andExpect(status().isOk());
        String definition = JsonPath.read(lire(lectrice, "/api/v1/surveillance/definitions").andReturn().getResponse()
                .getContentAsString(), "$[0].id");

        // Act
        ResultActions reponse = envoyer(approbatrice, "/api/v1/surveillance/definitions/" + definition + "/publication", "{}");

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitReserverLImportALAdministration() throws Exception {
        // Act
        ResultActions reponse = envoyer(lectrice, JEU + "/import", "");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitReserverLaConsultationALaLecture() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "laboratoire.lire"), JEU);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitComparerChaqueTenantASesPropresCatalogues() throws Exception {
        // Arrange
        String autreTenant = Jetons.porteur(UUID.randomUUID(), "surveillance.lire", "surveillance.administrer");

        // Act
        ResultActions reponse = envoyer(autreTenant, JEU + "/import", "");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.brouillons").value(0));
        lire(autreTenant, JEU).andExpect(jsonPath("$.definitions[0].etat").value("A_COMPLETER"));
    }

    private String catalogue(String code, List<String> valeurs) throws Exception {
        String catalogue = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \""
                + code + "\"}}"));
        for (String valeur : valeurs) {
            idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + valeur
                    + "\", \"libelles\": {\"fr-CA\": \"" + valeur + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        }
        return catalogue;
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
