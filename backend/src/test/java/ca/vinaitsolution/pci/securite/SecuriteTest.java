package ca.vinaitsolution.pci.securite;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Refus par défaut, tenant obligatoire dans le jeton, erreurs RFC 9457 corrélées (normes §8, OWASP API1/API5/API8). */
class SecuriteTest extends IntegrationPostgres {

    private static final String PATIENT = "/api/v1/patients/" + UUID.randomUUID();
    private final String lecteur = Jetons.porteur(UUID.randomUUID(), "patient.lire", "patient.creer");

    @Test
    void doitExigerUnJetonEtRepondreEnProbleme() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENT));

        // Assert
        reponse.andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.code").value("commun.securite.non-authentifie"))
                .andExpect(jsonPath("$.instance").value(startsWith("urn:pci:requete:")));
    }

    @Test
    void doitRejeterUnJetonSansTenant() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENT).header(HttpHeaders.AUTHORIZATION,
                Jetons.porteurSansLocataire("patient.lire")));

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRejeterUnJetonFalsifie() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENT).header(HttpHeaders.AUTHORIZATION, lecteur + "x"));

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserToutRouteNonDeclaree() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/inconnue").header(HttpHeaders.AUTHORIZATION, lecteur));

        // Assert
        reponse.andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("commun.securite.acces-refuse"));
    }

    @Test
    void doitRefuserUnIdentifiantMalFormeDansLeChemin() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/patients/pas-un-uuid").header(HttpHeaders.AUTHORIZATION,
                lecteur));

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("id"));
    }

    @Test
    void doitRefuserUnCorpsIllisible() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(post("/api/v1/patients").header(HttpHeaders.AUTHORIZATION, lecteur)
                .contentType(MediaType.APPLICATION_JSON).content("{pas du json"));

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("commun.requete.illisible"));
    }

    @Test
    void doitRefuserUnFormatDeContenuNonPrisEnCharge() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(post("/api/v1/patients").header(HttpHeaders.AUTHORIZATION, lecteur)
                .contentType(MediaType.TEXT_PLAIN).content("nom=Tremblay"));

        // Assert
        reponse.andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.code").value("commun.http.415"));
    }

    @Test
    void doitExposerLaSondeDeSanteSansAuthentification() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/actuator/health"));

        // Assert
        reponse.andExpect(status().isOk());
    }
}
