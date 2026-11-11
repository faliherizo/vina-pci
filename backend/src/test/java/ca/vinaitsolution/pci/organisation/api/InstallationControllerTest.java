package ca.vinaitsolution.pci.organisation.api;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** MT-03 de bout en bout sur PostgreSQL réel (CA-1 à CA-4, CA-6, CA-7) et type d'installation de MT-04 (CA-7). */
class InstallationControllerTest extends IntegrationPostgres {

    private static final String INSTALLATIONS = "/api/v1/installations";
    private static final String HGAT = "{\"code\": \"HGAT\", \"nom\": \"Hôpital de Gatineau\", \"activeDu\": \"2020-01-01\"}";
    private static final String UNITE_4E = "{\"code\": \"4E\", \"nom\": \"Médecine 4e est\"}";

    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "organisation.lire", "organisation.administrer");

    @Test
    void doitListerActiveUneInstallationCreee() throws Exception {
        // Arrange
        String id = idCree(creer(HGAT, administrateur));

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].code").value("HGAT"))
                .andExpect(jsonPath("$[0].nom").value("Hôpital de Gatineau"))
                .andExpect(jsonPath("$[0].activeDu").value("2020-01-01"))
                .andExpect(jsonPath("$[0].estActive").value(true));
    }

    @Test
    void doitIndiquerLEmplacementDeLInstallationCreee() throws Exception {
        // Act
        ResultActions reponse = creer(HGAT, administrateur);

        // Assert
        reponse.andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION,
                        "/api/v1/installations/" + JsonPath.read(reponse.andReturn().getResponse().getContentAsString(),
                                "$.id")));
    }

    @Test
    void doitRefuserUnCodeDejaUtiliseDansLeTenant() throws Exception {
        // Arrange
        creer(HGAT, administrateur).andExpect(status().isCreated());

        // Act
        ResultActions reponse = creer(HGAT, administrateur);

        // Assert
        reponse.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("organisation.installation.code-deja-utilise"));
    }

    @Test
    void doitPermettreLeMemeCodeDansUnAutreTenant() throws Exception {
        // Arrange
        creer(HGAT, administrateur).andExpect(status().isCreated());

        // Act
        ResultActions reponse = creer(HGAT, Jetons.porteur(UUID.randomUUID(), "organisation.administrer"));

        // Assert
        reponse.andExpect(status().isCreated());
    }

    @Test
    void doitRapporterLesChampsInvalides() throws Exception {
        // Act
        ResultActions reponse = creer("{\"code\": \"hgat\", \"nom\": \"Hôpital\"}", administrateur);

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("code"));
    }

    @Test
    void doitListerLUniteAjouteeALInstallation() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        String unite = idCree(creerUnite(installation, administrateur));

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/" + installation + "/unites")
                .header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(unite))
                .andExpect(jsonPath("$[0].installationId").value(installation))
                .andExpect(jsonPath("$[0].code").value("4E"));
    }

    @Test
    void doitRefuserUneUniteEnDoubleDansLInstallation() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        creerUnite(installation, administrateur).andExpect(status().isCreated());

        // Act
        ResultActions reponse = creerUnite(installation, administrateur);

        // Assert
        reponse.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("organisation.unite.code-deja-utilise"));
    }

    @Test
    void doitRefuserUneUniteDansUneInstallationFermee() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        fermer(installation, "{\"date\": \"2026-01-01\"}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = creerUnite(installation, administrateur);

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("organisation.installation.fermee"));
    }

    @Test
    void doitAfficherInactiveUneInstallationFermee() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        fermer(installation, "{\"date\": \"2026-01-01\"}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(jsonPath("$[0].estActive").value(false))
                .andExpect(jsonPath("$[0].activeAu").value("2026-01-01"));
    }

    @Test
    void doitExigerUneDateDeFermeture() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));

        // Act
        ResultActions reponse = fermer(installation, "{}");

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("date"))
                .andExpect(jsonPath("$.erreurs[0].code").value("organisation.installation.date-requise"));
    }

    @Test
    void doitRefuserUneFermetureAnterieureALOuverture() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));

        // Act
        ResultActions reponse = fermer(installation, "{\"date\": \"2019-12-31\"}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("organisation.installation.fermeture-invalide"));
    }

    @Test
    void doitIsolerLesUnitesDUneInstallationDUnAutreTenant() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        String voisin = Jetons.porteur(UUID.randomUUID(), "organisation.lire", "organisation.administrer");

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/" + installation + "/unites")
                .header(HttpHeaders.AUTHORIZATION, voisin));

        // Assert
        reponse.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("organisation.installation.introuvable"));
    }

    @Test
    void doitIsolerLAjoutDUniteDansUneInstallationDUnAutreTenant() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));
        String voisin = Jetons.porteur(UUID.randomUUID(), "organisation.administrer");

        // Act
        ResultActions reponse = creerUnite(installation, voisin);

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitIsolerLaFermetureDUneInstallationDUnAutreTenant() throws Exception {
        // Arrange
        String installation = idCree(creer(HGAT, administrateur));

        // Act
        ResultActions reponse = mvc.perform(post(INSTALLATIONS + "/" + installation + "/fermeture")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(UUID.randomUUID(), "organisation.administrer"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"date\": \"2027-01-01\"}"));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitNeListerAucuneInstallationDUnAutreTenant() throws Exception {
        // Arrange
        creer(HGAT, administrateur).andExpect(status().isCreated());

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(UUID.randomUUID(), "organisation.lire")));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void doitNeProposerAucunTypeSansCatalogueDesTypesDInstallation() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/types").header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void doitProposerLesTypesDuCatalogueDuTenant() throws Exception {
        // Arrange
        String type = typeInstallation("CH");

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS + "/types").header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(type))
                .andExpect(jsonPath("$[0].code").value("CH"))
                .andExpect(jsonPath("$[0].libelles.fr-CA").value("Centre hospitalier"))
                .andExpect(jsonPath("$[0].estEnVigueur").value(true));
    }

    @Test
    void doitListerLeTypeDUneInstallationClassee() throws Exception {
        // Arrange
        String type = typeInstallation("CH");
        creer("{\"code\": \"HGAT\", \"nom\": \"Hôpital de Gatineau\", \"typeId\": \"" + type + "\"}",
                administrateur).andExpect(status().isCreated());

        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, administrateur));

        // Assert
        reponse.andExpect(jsonPath("$[0].typeId").value(type));
    }

    @Test
    void doitRefuserUnTypeDInstallationInconnu() throws Exception {
        // Act
        ResultActions reponse = creer("{\"code\": \"HGAT\", \"nom\": \"Hôpital de Gatineau\", \"typeId\": \""
                + UUID.randomUUID() + "\"}", administrateur);

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("typeId"))
                .andExpect(jsonPath("$.erreurs[0].code").value("organisation.installation.type-inconnu"));
    }

    @Test
    void doitRefuserLaCreationSansPermissionDAdministrer() throws Exception {
        // Act
        ResultActions reponse = creer(HGAT, Jetons.porteur(locataire, "organisation.lire"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLaLectureSansPermission() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(INSTALLATIONS)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "patient.lire")));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    /** Prépare le catalogue « type-installation » du tenant et une valeur, par l'API du module referentiel (MT-04). */
    private String typeInstallation(String code) throws Exception {
        String referentiel = Jetons.porteur(locataire, "referentiel.administrer");
        String catalogue = idCree(mvc.perform(post("/api/v1/referentiels/catalogues")
                .header(HttpHeaders.AUTHORIZATION, referentiel).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"type-installation\", \"libelles\": {\"fr-CA\": \"Types d'installation\"}}")));
        return idCree(mvc.perform(post("/api/v1/referentiels/catalogues/" + catalogue + "/valeurs")
                .header(HttpHeaders.AUTHORIZATION, referentiel).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"Centre hospitalier\"}, "
                        + "\"effetDu\": \"2020-01-01\"}")));
    }

    private ResultActions creer(String corps, String jeton) throws Exception {
        return mvc.perform(post(INSTALLATIONS).header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions creerUnite(String installation, String jeton) throws Exception {
        return mvc.perform(post(INSTALLATIONS + "/" + installation + "/unites").header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON).content(UNITE_4E));
    }

    private ResultActions fermer(String installation, String corps) throws Exception {
        return mvc.perform(post(INSTALLATIONS + "/" + installation + "/fermeture")
                .header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.id");
    }
}
