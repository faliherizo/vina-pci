package ca.vinaitsolution.pci.locataire.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MT-10 a sur la chaîne de sécurité réelle : module désactivé par la console → 403 sur ses routes et absent de la session de
 * l'utilisateur (CA-2) ; réactivé → accès rendu (CA-3) ; socle, inconnu et dépendance refusés (CA-4) ; jeton de tenant refusé (CA-5).
 */
class ModulesLocataireControllerTest extends IntegrationPostgres {

    private final UUID locataire = UUID.randomUUID();
    private final String utilisateur = Jetons.porteur(locataire, "alerte.lire", "surveillance.lire");
    private final String operateur = Jetons.porteurPlateforme("plateforme.locataires.lire", "plateforme.locataires.administrer");

    private ResultActions definir(String inactifs) throws Exception {
        return mvc.perform(post("/api/v1/plateforme/locataires/" + locataire + "/modules").header(HttpHeaders.AUTHORIZATION, operateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"inactifs\": " + inactifs + "}"));
    }

    @Test
    void doitListerLesModulesDuTenantAvecLeSocle() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/plateforme/locataires/" + locataire + "/modules")
                .header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$[?(@.code == 'alerte')].estActif").value(true))
                .andExpect(jsonPath("$[?(@.code == 'alerte')].dependances[0]").value("surveillance"))
                .andExpect(jsonPath("$[?(@.code == 'identite')].estSocle").value(true));
    }

    @Test
    void doitRefuserLesRoutesEtRetirerLeMenuDUnModuleDesactive() throws Exception {
        // Arrange
        definir("[\"alerte\"]").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/alertes/parametres").header(HttpHeaders.AUTHORIZATION, utilisateur));

        // Assert
        reponse.andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/configuration/session").header(HttpHeaders.AUTHORIZATION, utilisateur))
                .andExpect(jsonPath("$.permissions", not(hasItem("alerte.lire")))).andExpect(jsonPath("$.permissions", hasItem("surveillance.lire")));
    }

    @Test
    void doitRendreLAccesAUnModuleReactive() throws Exception {
        // Arrange
        definir("[\"alerte\"]").andExpect(status().isNoContent());
        definir("[]").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/configuration/session").header(HttpHeaders.AUTHORIZATION, utilisateur));

        // Assert
        reponse.andExpect(jsonPath("$.permissions", hasItem("alerte.lire")));
    }

    @Test
    void doitRefuserSocleModuleInconnuEtDependanceRequise() throws Exception {
        // Act
        ResultActions reponse = definir("[\"identite\", \"inconnu\", \"surveillance\"]");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[*].code", hasItem("locataire.module-socle")))
                .andExpect(jsonPath("$.erreurs[*].code", hasItem("locataire.module-inconnu")))
                .andExpect(jsonPath("$.erreurs[*].code", hasItem("locataire.module-dependance")));
    }

    @Test
    void doitRefuserUnTenantInconnuEtUnJetonDeTenant() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/plateforme/locataires/" + UUID.randomUUID() + "/modules")
                .header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/plateforme/locataires/" + locataire + "/modules").header(HttpHeaders.AUTHORIZATION, utilisateur))
                .andExpect(status().isForbidden());
    }
}
