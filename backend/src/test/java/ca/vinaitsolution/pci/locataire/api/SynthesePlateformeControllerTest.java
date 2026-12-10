package ca.vinaitsolution.pci.locataire.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** ST-65 de bout en bout sur PostgreSQL réel : vue d'ensemble de la console et tenants vus depuis un module (CA-1, CA-3). */
class SynthesePlateformeControllerTest extends IntegrationPostgres {

    private static final String SYNTHESE = "/api/v1/plateforme/synthese";
    private static final String MODULES = "/api/v1/plateforme/modules";
    private final String operateur = Jetons.porteurPlateforme("plateforme.locataires.lire");

    @Test
    void doitRendreLaVueDEnsembleDeLaPlateforme() throws Exception {
        // Arrange
        Jetons.inscrire(UUID.randomUUID());

        // Act
        ResultActions reponse = mvc.perform(get(SYNTHESE).header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.locataires").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.actifs").value(greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.modules[?(@.code == 'surveillance')].dependants[*]", hasItem("alerte")))
                .andExpect(jsonPath("$.modules[?(@.code == 'identite')].estSocle", hasItem(true)));
    }

    @Test
    void doitRendreLesTenantsDUnModulePagines() throws Exception {
        // Arrange
        Jetons.inscrire(UUID.randomUUID());

        // Act
        ResultActions reponse = mvc.perform(get(MODULES + "/alerte/locataires?taille=1").header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.elements.length()").value(1))
                .andExpect(jsonPath("$.elements[0].statut").exists())
                .andExpect(jsonPath("$.elements[0].estModuleActif").isBoolean())
                .andExpect(jsonPath("$.total").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void doitRefuserUnModuleInconnu() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(MODULES + "/inexistant/locataires").header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("locataire.module-introuvable"));
    }

    @Test
    void doitRefuserLaVueDEnsembleSansLaPermissionDeLecture() throws Exception {
        // Arrange
        String facturation = Jetons.porteurPlateforme("plateforme.facturation.lire");

        // Act
        ResultActions reponse = mvc.perform(get(SYNTHESE).header(HttpHeaders.AUTHORIZATION, facturation));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLesTenantsDUnModuleSansLaPermissionDeLecture() throws Exception {
        // Arrange
        String facturation = Jetons.porteurPlateforme("plateforme.facturation.lire");

        // Act
        ResultActions reponse = mvc.perform(get(MODULES + "/alerte/locataires").header(HttpHeaders.AUTHORIZATION, facturation));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLaVueDEnsembleAUnJetonDeTenant() throws Exception {
        // Arrange
        UUID tenant = UUID.randomUUID();
        Jetons.inscrire(tenant);
        String jetonDeTenant = Jetons.porteur(tenant, "plateforme.locataires.lire");

        // Act
        ResultActions reponse = mvc.perform(get(SYNTHESE).header(HttpHeaders.AUTHORIZATION, jetonDeTenant));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLesTenantsDUnModuleAUnJetonDeTenant() throws Exception {
        // Arrange
        UUID tenant = UUID.randomUUID();
        Jetons.inscrire(tenant);
        String jetonDeTenant = Jetons.porteur(tenant, "plateforme.locataires.lire");

        // Act
        ResultActions reponse = mvc.perform(get(MODULES + "/alerte/locataires").header(HttpHeaders.AUTHORIZATION, jetonDeTenant));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitTairePourChaqueTenantLAdministrateurInitialEtLeMotifDeSuspension() throws Exception {
        // Arrange
        Jetons.inscrire(UUID.randomUUID());

        // Act
        ResultActions reponse = mvc.perform(get(MODULES + "/alerte/locataires?taille=1").header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.elements[0].administrateurInitial").doesNotExist())
                .andExpect(jsonPath("$.elements[0].motifSuspension").doesNotExist());
    }

    @Test
    void doitNeRendreQueDesDecomptesDansLaVueDEnsemble() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(SYNTHESE).header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.elements").doesNotExist())
                .andExpect(jsonPath("$..administrateurInitial").isEmpty()).andExpect(jsonPath("$..motifSuspension").isEmpty());
    }
}
