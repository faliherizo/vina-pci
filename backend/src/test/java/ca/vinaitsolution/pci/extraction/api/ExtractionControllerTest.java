package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-45 (ADR 0049, B.2.5) de bout en bout sur PostgreSQL réel : la personne émet une clé, Excel lit le flux des cas avec cette clé, et la
 * clé n'ouvre rien d'autre ; révoquée ou falsifiée, elle est refusée ; seule sa propriétaire la voit et la révoque.
 */
class ExtractionControllerTest extends IntegrationPostgres {

    private static final String CLES = "/api/v1/extraction/cles";
    private static final String FLUX_CAS = "/api/v1/analytique/flux/cas?debut=2026-01-01&fin=2026-06-30&programmeId="
            + UUID.randomUUID();
    private final UUID locataire = UUID.randomUUID();
    private final String analyste = Jetons.porteur(locataire, "extraction.utiliser", "analytique.lire");
    private final String collegue = Jetons.porteur(locataire, "extraction.utiliser");

    @Test
    void doitRemettreLaCleUneFoisSansMiseEnCacheEtLaListerSansSecret() throws Exception {
        // Act
        ResultActions reponse = emettre(analyste, "{\"libelle\":\"Classeur mensuel\",\"joursValidite\":7}");

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith(CLES + "/")))
                .andExpect(jsonPath("$.cle").value(startsWith("pci_ext_" + locataire + "_")));
        lire(analyste, CLES).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].libelle").value("Classeur mensuel"))
                .andExpect(jsonPath("$.elements[0].etat").value("ACTIVE"))
                .andExpect(jsonPath("$.elements[0].cle").doesNotExist());
        lire(collegue, CLES).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitOuvrirLeFluxDesCasDeIdentifieAExcelEtConsignerLUtilisation() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"));
        lire(analyste, CLES).andExpect(jsonPath("$.elements[0].derniereUtilisation").isNotEmpty());
        lire(cle, "/api/v1/analytique/flux/indicateurs/" + UUID.randomUUID() + "?debut=2026-01-01&fin=2026-06-30&installationId="
                + UUID.randomUUID()).andExpect(status().isNotFound());
    }

    @Test
    void doitFermerALaCleToutCeQuiNEstPasUnFluxEnLecture() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = lire(cle, CLES);

        // Assert
        reponse.andExpect(status().isForbidden());
        lire(cle, "/api/v1/analytique/indicateurs").andExpect(status().isForbidden());
        emettre(cle, "{\"libelle\":\"Rebond\"}").andExpect(status().isForbidden());
    }

    @Test
    void doitBornerLaCleAuxPermissionsDeSaProprietaire() throws Exception {
        // Arrange
        String cle = cle(collegue);

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUneCleRevoqueeOuFalsifiee() throws Exception {
        // Arrange
        String cle = cle(analyste);
        String id = JsonPath.read(lire(analyste, CLES).andReturn().getResponse().getContentAsString(), "$.elements[0].id");
        String falsifiee = cle.substring(0, cle.indexOf('.') + 1) + "secret-falsifie-de-quarante-trois-caracteres";

        // Act
        ResultActions revocation = revoquer(analyste, id);

        // Assert
        revocation.andExpect(status().isNoContent());
        lire(cle, FLUX_CAS).andExpect(status().isUnauthorized());
        lire(falsifiee, FLUX_CAS).andExpect(status().isUnauthorized());
        lire("Bearer pci_ext_illisible", FLUX_CAS).andExpect(status().isUnauthorized());
        cle(analyste);
        revoquer(analyste, id).andExpect(status().isUnprocessableContent());
        lire(analyste, CLES).andExpect(jsonPath("$.elements[1].etat").value("REVOQUEE"));
    }

    @Test
    void doitTaireLaCleDUneAutrePersonneEtExigerLaPermission() throws Exception {
        // Arrange
        cle(analyste);
        String id = JsonPath.read(lire(analyste, CLES).andReturn().getResponse().getContentAsString(), "$.elements[0].id");

        // Act
        ResultActions reponse = revoquer(collegue, id);

        // Assert
        reponse.andExpect(status().isNotFound());
        emettre(Jetons.porteur(locataire, "analytique.lire"), "{\"libelle\":\"Sans droit\"}").andExpect(status().isForbidden());
        emettre(analyste, "{\"libelle\":\" \"}").andExpect(status().isBadRequest());
        emettre(analyste, "{\"libelle\":\"Trimestre\",\"joursValidite\":91}").andExpect(status().isBadRequest());
    }

    private String cle(String jeton) throws Exception {
        return "Bearer " + JsonPath.read(emettre(jeton, "{\"libelle\":\"Classeur\"}").andReturn().getResponse().getContentAsString(), "$.cle");
    }

    private ResultActions emettre(String jeton, String corps) throws Exception {
        return mvc.perform(post(CLES).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions revoquer(String jeton, String id) throws Exception {
        return mvc.perform(post(CLES + "/" + id + "/revocation").header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }
}
