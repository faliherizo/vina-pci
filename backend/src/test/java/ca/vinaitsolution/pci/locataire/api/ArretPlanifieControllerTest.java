package ca.vinaitsolution.pci.locataire.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-41 sur la chaîne de sécurité réelle : publication depuis la console (R-1 à R-4), bandeau des seuls tenants visés (R-5),
 * retrait (R-6) et refus par défaut (R-7). Horloge réelle : l'arrêt commence dans deux jours.
 */
class ArretPlanifieControllerTest extends IntegrationPostgres {

    private static final String ARRETS = "/api/v1/plateforme/arrets";
    private static final String BANDEAU = "/api/v1/arrets-planifies";

    private final UUID vise = UUID.randomUUID();
    private final UUID autre = UUID.randomUUID();
    private final String utilisateurVise = Jetons.porteur(vise);
    private final String utilisateurAutre = Jetons.porteur(autre);
    private final String operateur = Jetons.porteurPlateforme("plateforme.arrets.lire", "plateforme.arrets.administrer");
    private final Instant debut = Instant.now().plus(Duration.ofDays(2)).truncatedTo(ChronoUnit.SECONDS);

    private ResultActions publier(String corps) throws Exception {
        return mvc.perform(post(ARRETS).header(HttpHeaders.AUTHORIZATION, operateur).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private String avisPour(String cible, Instant commenceLe) {
        return "{\"debut\": \"" + commenceLe + "\", \"fin\": \"" + commenceLe.plus(Duration.ofHours(2)) + "\", "
                + "\"messageFr\": \"Mise à jour de la plateforme\", \"messageEn\": \"Platform update\", " + cible + "}";
    }

    private String publierPourLeTenantVise() throws Exception {
        return JsonPath.read(publier(avisPour("\"tousLesLocataires\": false, \"locataires\": [\"" + vise + "\"]", debut))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }

    @Test
    void doitPublierUnAvisEtLeListerDansLaConsole() throws Exception {
        // Act
        ResultActions reponse = publier(avisPour("\"tousLesLocataires\": false, \"locataires\": [\"" + vise + "\"]", debut));

        // Assert
        String id = JsonPath.read(reponse.andExpect(status().isCreated()).andExpect(header().exists(HttpHeaders.LOCATION))
                .andReturn().getResponse().getContentAsString(), "$.id");
        String filtre = "$.elements[?(@.id == '" + id + "')]";
        mvc.perform(get(ARRETS).param("taille", "100").header(HttpHeaders.AUTHORIZATION, operateur)).andExpect(status().isOk())
                .andExpect(jsonPath(filtre + ".locataires[0]").value(vise.toString()))
                .andExpect(jsonPath(filtre + ".tousLesLocataires").value(false))
                .andExpect(jsonPath(filtre + ".messageEn").value("Platform update"));
    }

    @Test
    void doitMontrerLeBandeauAuxSeulsTenantsVises() throws Exception {
        // Arrange
        String id = publierPourLeTenantVise();

        // Act
        ResultActions reponse = mvc.perform(get(BANDEAU).header(HttpHeaders.AUTHORIZATION, utilisateurVise));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem(id)))
                .andExpect(jsonPath("$[?(@.id == '" + id + "')].messageFr").value("Mise à jour de la plateforme"));
        mvc.perform(get(BANDEAU).header(HttpHeaders.AUTHORIZATION, utilisateurAutre)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem(id))));
    }

    @Test
    void doitRefuserUnPreavisInsuffisantAvecUnCodeStable() throws Exception {
        // Arrange
        Instant dansUneHeure = Instant.now().plus(Duration.ofHours(1)).truncatedTo(ChronoUnit.SECONDS);

        // Act
        ResultActions reponse = publier(avisPour("\"tousLesLocataires\": true", dansUneHeure));

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("locataire.arret.preavis-insuffisant"));
    }

    @Test
    void doitRefuserUneSaisieInvalideChampParChamp() throws Exception {
        // Act
        ResultActions reponse = publier("{\"debut\": \"" + debut + "\", \"fin\": \"" + debut + "\", \"messageFr\": \"\", "
                + "\"messageEn\": \"Update\", \"tousLesLocataires\": false, \"locataires\": [\"" + UUID.randomUUID() + "\"]}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("fin"))
                .andExpect(jsonPath("$.erreurs[1].champ").value("messageFr"))
                .andExpect(jsonPath("$.erreurs[2].code").value("locataire.arret.locataire-inconnu"));
    }

    @Test
    void doitRetirerLAvisPuisRefuserUnSecondRetrait() throws Exception {
        // Arrange
        String id = publierPourLeTenantVise();

        // Act
        ResultActions reponse = mvc.perform(post(ARRETS + "/" + id + "/retrait").header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isNoContent());
        mvc.perform(get(BANDEAU).header(HttpHeaders.AUTHORIZATION, utilisateurVise)).andExpect(jsonPath("$[*].id", not(hasItem(id))));
        mvc.perform(post(ARRETS + "/" + id + "/retrait").header(HttpHeaders.AUTHORIZATION, operateur)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("locataire.arret.deja-retire"));
        mvc.perform(post(ARRETS + "/" + UUID.randomUUID() + "/retrait").header(HttpHeaders.AUTHORIZATION, operateur))
                .andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserLaConsoleAUnJetonDeTenant() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(ARRETS).header(HttpHeaders.AUTHORIZATION, utilisateurVise));

        // Assert
        reponse.andExpect(status().isForbidden());
        mvc.perform(post(ARRETS).header(HttpHeaders.AUTHORIZATION, utilisateurVise).contentType(MediaType.APPLICATION_JSON)
                .content(avisPour("\"tousLesLocataires\": true", debut))).andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLeBandeauAUnJetonDePlateforme() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(BANDEAU).header(HttpHeaders.AUTHORIZATION, operateur));

        // Assert
        reponse.andExpect(status().isForbidden());
    }
}
