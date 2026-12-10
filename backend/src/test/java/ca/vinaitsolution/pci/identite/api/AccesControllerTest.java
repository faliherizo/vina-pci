package ca.vinaitsolution.pci.identite.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** MT-07 de bout en bout sur PostgreSQL réel (Spring Data JPA / Hibernate) : critères CA-1 à CA-6 et CA-T de la fiche. */
class AccesControllerTest extends IntegrationPostgres {

    private static final String ACCES = "/api/v1/acces";

    @Autowired
    private RoleRepository roles;
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "identite.lire", "identite.administrer",
            "organisation.lire", "organisation.administrer");

    @Test
    void doitCreerUnRoleEtLeLister() throws Exception {
        // Arrange
        String role = idCree(role("conseillere-pci", "\"patient.lire\", \"organisation.lire\""));

        // Act
        ResultActions reponse = lire(ACCES + "/roles");

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.code == 'conseillere-pci')].id").value(hasItem(role)))
                .andExpect(jsonPath("$[?(@.code == 'conseillere-pci')].nom").value(hasItem("Rôle conseillere-pci")))
                .andExpect(jsonPath("$[?(@.code == 'conseillere-pci')].permissions[0]").value(hasItem("organisation.lire")))
                .andExpect(jsonPath("$[?(@.code == 'conseillere-pci')].permissions[1]").value(hasItem("patient.lire")));
    }

    @Test
    void doitIndiquerLEmplacementDuRoleCree() throws Exception {
        // Act
        ResultActions reponse = role("conseillere-pci", "\"patient.lire\"");

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(header().string(HttpHeaders.LOCATION,
                ACCES + "/roles/" + JsonPath.read(reponse.andReturn().getResponse().getContentAsString(), "$.id")));
    }

    @Test
    void doitListerLesPermissionsAttribuablesSansCellesDeLaPlateforme() throws Exception {
        // Act
        ResultActions reponse = lire(ACCES + "/permissions");

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItems("patient.identifiant.demasquer", "identite.administrer",
                        "organisation.lire", "referentiel.administrer")))
                .andExpect(jsonPath("$", not(hasItem("plateforme.locataires.lire"))));
    }

    @Test
    void doitRefuserUnePermissionInconnue() throws Exception {
        // Act
        ResultActions reponse = role("conseillere-pci", "\"patient.tout\"");

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("permissions"))
                .andExpect(jsonPath("$.erreurs[0].code").value("identite.role.permission-inconnue"));
    }

    @Test
    void doitRefuserUnePermissionDeLaPlateforme() throws Exception {
        // Act
        ResultActions reponse = role("operateur", "\"plateforme.locataires.administrer\"");

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].code").value("identite.role.permissions-invalides"));
    }

    @Test
    void doitRefuserUnCodeDeRoleDejaUtilise() throws Exception {
        // Arrange
        idCree(role("conseillere-pci", "\"patient.lire\""));

        // Act
        ResultActions reponse = role("conseillere-pci", "\"patient.lire\"");

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("identite.role.code-deja-utilise"));
    }

    @Test
    void doitInscrireEtListerUnUtilisateur() throws Exception {
        // Arrange
        String id = idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = lire(ACCES + "/utilisateurs?taille=5");

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$.elements[?(@.sujet == 'jtremblay')].id").value(hasItem(id)))
                .andExpect(jsonPath("$.elements[?(@.sujet == 'jtremblay')].nomAffiche").value(hasItem("Jeanne Tremblay")))
                .andExpect(jsonPath("$.elements[?(@.sujet == 'jtremblay')].estActif").value(hasItem(true)));
    }

    @Test
    void doitRefuserUnSujetDejaInscrit() throws Exception {
        // Arrange
        idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = utilisateur("jtremblay");

        // Assert
        reponse.andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("identite.utilisateur.sujet-deja-inscrit"));
    }

    @Test
    void doitRefuserLeDemasquageAUnRoleQuiNeLePermetPas() throws Exception {
        // Arrange
        attribuer(idCree(utilisateur("jtremblay")), idCree(role("conseillere-pci", "\"patient.lire\"")), null);

        // Act
        ResultActions reponse = mvc.perform(post("/api/v1/patients/" + UUID.randomUUID() + "/identifiants/"
                + UUID.randomUUID() + "/demasquage").header(HttpHeaders.AUTHORIZATION, Jetons.porteurSujet(locataire,
                "jtremblay")).contentType(MediaType.APPLICATION_JSON).content("{\"motif\": \"Suivi du cas\"}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitAccorderLesPermissionsDuRoleAttribue() throws Exception {
        // Arrange
        attribuer(idCree(utilisateur("jtremblay")), idCree(role("lecteur", "\"organisation.lire\"")), null);

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurSujet(locataire, "jtremblay"));

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitRefuserLaRequeteSuivanteApresRevocation() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        String attribution = idCree(attribuer(utilisateur, idCree(role("lecteur", "\"organisation.lire\"")), null));
        envoyer(ACCES + "/utilisateurs/" + utilisateur + "/attributions/" + attribution + "/retrait", "{}")
                .andExpect(status().isNoContent());

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurSujet(locataire, "jtremblay"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserLaRequeteSuivanteDUnUtilisateurDesactive() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        attribuer(utilisateur, idCree(role("lecteur", "\"organisation.lire\"")), null);
        envoyer(ACCES + "/utilisateurs/" + utilisateur + "/desactivation", "{}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurSujet(locataire, "jtremblay"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitServirDeNouveauUnUtilisateurReactive() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        attribuer(utilisateur, idCree(role("lecteur", "\"organisation.lire\"")), null);
        envoyer(ACCES + "/utilisateurs/" + utilisateur + "/desactivation", "{}");
        envoyer(ACCES + "/utilisateurs/" + utilisateur + "/reactivation", "{}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurSujet(locataire, "jtremblay"));

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitRefuserDeDesactiverDeuxFois() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        envoyer(ACCES + "/utilisateurs/" + utilisateur + "/desactivation", "{}");

        // Act
        ResultActions reponse = envoyer(ACCES + "/utilisateurs/" + utilisateur + "/desactivation", "{}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("identite.utilisateur.deja-desactive"));
    }

    @Test
    void doitDonnerALAdministrateurInitialLesSeulsAccesDAdministration() throws Exception {
        // Arrange
        String initial = Jetons.porteurSujet(locataire, "administrateur-initial-test");
        mvc.perform(get(ACCES + "/roles").header(HttpHeaders.AUTHORIZATION, initial)).andExpect(status().isOk());

        // Act
        ResultActions reponse = installationsPar(initial);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitPermettreALAdministrateurInitialSeulDeSAttribuerUnRole() throws Exception {
        // Arrange
        String initial = Jetons.porteurSujet(UUID.randomUUID(), "administrateur-initial-test");
        String role = idCree(par(initial, ACCES + "/roles", "{\"code\": \"lecteur\", \"nom\": \"Lecteur\", "
                + "\"permissions\": [\"organisation.lire\"]}"));
        String lui = idCree(par(initial, ACCES + "/utilisateurs", "{\"sujet\": \"administrateur-initial-test\", "
                + "\"nomAffiche\": \"Administrateur initial\"}"));
        idCree(par(initial, ACCES + "/utilisateurs/" + lui + "/attributions", "{\"roleId\": \"" + role + "\"}"));

        // Act
        ResultActions reponse = installationsPar(initial);

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitRefuserALAdministrateurInitialDeSAttribuerUnRoleQuandIlNEstPlusSeul() throws Exception {
        // Arrange
        String initial = Jetons.porteurSujet(locataire, "administrateur-initial-test");
        String role = idCree(role("lecteur", "\"organisation.lire\""));
        String lui = idCree(utilisateur("administrateur-initial-test"));
        String collegue = idCree(utilisateur("collegue"));

        // Act
        ResultActions reponse = par(initial, ACCES + "/utilisateurs/" + lui + "/attributions", "{\"roleId\": \"" + role + "\"}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("identite.attribution.auto-attribution"));
        idCree(par(initial, ACCES + "/utilisateurs/" + collegue + "/attributions", "{\"roleId\": \"" + role + "\"}"));
    }

    @Test
    void doitLimiterLesInstallationsALaPorteeAttribuee() throws Exception {
        // Arrange
        String hull = idCree(installation("HULL"));
        idCree(installation("HGAT"));

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurLimite(locataire, UUID.fromString(hull), "organisation.lire"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("HULL"));
    }

    @Test
    void doitMasquerLesUnitesDUneInstallationHorsPortee() throws Exception {
        // Arrange
        String hull = idCree(installation("HULL"));
        String gatineau = idCree(installation("HGAT"));

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/installations/" + gatineau + "/unites").header(
                HttpHeaders.AUTHORIZATION, Jetons.porteurLimite(locataire, UUID.fromString(hull), "organisation.lire")));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserUneAttributionSurUneInstallationInconnue() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        String role = idCree(role("lecteur", "\"organisation.lire\""));

        // Act
        ResultActions reponse = attribuer(utilisateur, role, UUID.randomUUID().toString());

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].code").value("identite.attribution.installation-inconnue"));
    }

    @Test
    void doitListerLesAttributionsDUnUtilisateur() throws Exception {
        // Arrange
        String hull = idCree(installation("HULL"));
        String utilisateur = idCree(utilisateur("jtremblay"));
        String attribution = idCree(attribuer(utilisateur, idCree(role("lecteur", "\"organisation.lire\"")), hull));

        // Act
        ResultActions reponse = lire(ACCES + "/utilisateurs/" + utilisateur + "/attributions");

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(attribution))
                .andExpect(jsonPath("$[0].codeRole").value("lecteur"))
                .andExpect(jsonPath("$[0].installationId").value(hull));
    }

    @Test
    void doitRefuserUneAttributionEnDouble() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));
        String role = idCree(role("lecteur", "\"organisation.lire\""));
        idCree(attribuer(utilisateur, role, null));

        // Act
        ResultActions reponse = attribuer(utilisateur, role, null);

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("identite.attribution.deja-existante"));
    }

    @Test
    void doitExigerLeRoleDeLAttribution() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = envoyer(ACCES + "/utilisateurs/" + utilisateur + "/attributions", "{}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("identite.attribution.role-requis"));
    }

    @Test
    void doitRefuserLeRoleDUnAutreTenant() throws Exception {
        // Arrange
        String etranger = idCree(par(Jetons.porteur(UUID.randomUUID(), "identite.administrer"), ACCES + "/roles",
                "{\"code\": \"lecteur\", \"nom\": \"Lecteur\", \"permissions\": [\"organisation.lire\"]}"));
        String utilisateur = idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = attribuer(utilisateur, etranger, null);

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("identite.attribution.role-inconnu"));
    }

    @Test
    void doitIsolerLesAttributionsDUnUtilisateurDUnAutreTenant() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = mvc.perform(get(ACCES + "/utilisateurs/" + utilisateur + "/attributions")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(UUID.randomUUID(), "identite.lire")));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserDeRetirerUneAttributionInconnue() throws Exception {
        // Arrange
        String utilisateur = idCree(utilisateur("jtremblay"));

        // Act
        ResultActions reponse = envoyer(ACCES + "/utilisateurs/" + utilisateur + "/attributions/" + UUID.randomUUID()
                + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserLaCreationDeRoleSansPermissionDAdministrer() throws Exception {
        // Act
        ResultActions reponse = par(Jetons.porteur(locataire, "identite.lire"), ACCES + "/roles", "{}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRedefinirLeNomEtLesPermissionsDUnRole() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\""));

        // Act
        ResultActions reponse = redefinir(administrateur, role, "Pilote applicatif", "\"organisation.lire\"");

        // Assert
        reponse.andExpect(status().isNoContent());
        assertThat(roles.charger(new LocataireId(locataire), new RoleId(UUID.fromString(role)))).get()
                .extracting(relu -> relu.definition().nom().valeur(), relu -> relu.permissions().codes())
                .containsExactly("Pilote applicatif", Set.of("organisation.lire"));
    }

    @Test
    void doitAppliquerLesDroitsRedefinisALaRequeteSuivanteDuDetenteur() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\""));
        attribuer(idCree(utilisateur("jtremblay")), role, null);
        redefinir(administrateur, role, "Pilote applicatif", "\"organisation.lire\"").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = installationsPar(Jetons.porteurSujet(locataire, "jtremblay"));

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitRetirerAuDetenteurLesDroitsOtesDuRole() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\", \"organisation.lire\""));
        attribuer(idCree(utilisateur("jtremblay")), role, null);
        redefinir(administrateur, role, "Pilote applicatif", "\"organisation.lire\"").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/patients/" + UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteurSujet(locataire, "jtremblay")));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserQueLeDetenteurRedefinisseSonPropreRole() throws Exception {
        // Arrange
        String role = idCree(role("gestion-acces", "\"identite.lire\", \"identite.administrer\""));
        attribuer(idCree(utilisateur("jtremblay")), role, null);

        // Act
        ResultActions reponse = redefinir(Jetons.porteurSujet(locataire, "jtremblay"), role, "Gestion des accès",
                "\"identite.administrer\", \"patient.lire\"");

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("identite.role.detenu-par-le-demandeur"));
    }

    @Test
    void doitRefuserDeRedefinirUnRoleDUnAutreTenant() throws Exception {
        // Arrange
        String etranger = idCree(par(Jetons.porteur(UUID.randomUUID(), "identite.administrer"), ACCES + "/roles",
                "{\"code\": \"lecteur\", \"nom\": \"Lecteur\", \"permissions\": [\"organisation.lire\"]}"));

        // Act
        ResultActions reponse = redefinir(administrateur, etranger, "Lecteur", "\"patient.lire\"");

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("identite.role.introuvable"));
    }

    @Test
    void doitRefuserUneRedefinitionSansPermissionDAdministrer() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\""));

        // Act
        ResultActions reponse = redefinir(Jetons.porteur(locataire, "identite.lire"), role, "Pilote", "\"patient.lire\"");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRetirerUnRoleQuePersonneNeDetient() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\""));

        // Act
        ResultActions reponse = envoyer(ACCES + "/roles/" + role + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isNoContent());
        assertThat(roles.charger(new LocataireId(locataire), new RoleId(UUID.fromString(role)))).isEmpty();
    }

    @Test
    void doitRefuserDeRetirerUnRoleDUnAutreTenant() throws Exception {
        // Arrange
        String etranger = idCree(par(Jetons.porteur(UUID.randomUUID(), "identite.administrer"), ACCES + "/roles",
                "{\"code\": \"lecteur\", \"nom\": \"Lecteur\", \"permissions\": [\"organisation.lire\"]}"));

        // Act
        ResultActions reponse = envoyer(ACCES + "/roles/" + etranger + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("identite.role.introuvable"));
    }

    @Test
    void doitRefuserDeRetirerUnRoleEncoreAttribue() throws Exception {
        // Arrange
        String role = idCree(role("pilote", "\"patient.lire\""));
        attribuer(idCree(utilisateur("jtremblay")), role, null);

        // Act
        ResultActions reponse = envoyer(ACCES + "/roles/" + role + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("identite.role.encore-attribue"));
    }

    @Test
    void doitRefuserLeRetraitDUnRoleInconnu() throws Exception {
        // Act
        ResultActions reponse = envoyer(ACCES + "/roles/" + UUID.randomUUID() + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("identite.role.introuvable"));
    }

    private ResultActions redefinir(String jeton, String role, String nom, String permissions) throws Exception {
        return mvc.perform(put(ACCES + "/roles/" + role).header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\": \"" + nom + "\", \"permissions\": [" + permissions + "]}"));
    }

    private ResultActions role(String code, String permissions) throws Exception {
        return envoyer(ACCES + "/roles", "{\"code\": \"" + code + "\", \"nom\": \"Rôle " + code + "\", \"permissions\": ["
                + permissions + "]}");
    }

    private ResultActions utilisateur(String sujet) throws Exception {
        return envoyer(ACCES + "/utilisateurs", "{\"sujet\": \"" + sujet + "\", \"nomAffiche\": \"Jeanne Tremblay\"}");
    }

    private ResultActions attribuer(String utilisateur, String role, String installation) throws Exception {
        String portee = installation == null ? "" : ", \"installationId\": \"" + installation + "\"";
        return envoyer(ACCES + "/utilisateurs/" + utilisateur + "/attributions", "{\"roleId\": \"" + role + "\"" + portee
                + "}");
    }

    private ResultActions installation(String code) throws Exception {
        return envoyer("/api/v1/installations", "{\"code\": \"" + code + "\", \"nom\": \"Installation " + code + "\", "
                + "\"activeDu\": \"2020-01-01\"}");
    }

    private ResultActions installationsPar(String jeton) throws Exception {
        return mvc.perform(get("/api/v1/installations").header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions envoyer(String chemin, String corps) throws Exception {
        return par(administrateur, chemin, corps);
    }

    private ResultActions par(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions lire(String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, administrateur));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),
                "$.id");
    }
}
