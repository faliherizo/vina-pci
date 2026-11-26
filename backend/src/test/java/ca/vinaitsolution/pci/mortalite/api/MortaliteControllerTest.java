package ca.vinaitsolution.pci.mortalite.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-22 de bout en bout sur PostgreSQL réel : déclaration, second décès refusé, retrait (CA-1, CA-6), rapport et période inversée
 * (CA-2, CA-5), permissions et autre tenant (CA-T).
 */
class MortaliteControllerTest extends IntegrationPostgres {

    private static final String RAPPORT = "/api/v1/mortalite/rapport?debut=2026-10-01&fin=2026-10-31";
    private final UUID locataire = UUID.randomUUID();
    private final String conseillere = Jetons.porteur(locataire, "mortalite.lire", "mortalite.declarer");
    private String installation;
    private UUID patient;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        installation = idCree(envoyer(Jetons.porteur(locataire, "organisation.lire", "organisation.administrer"), "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        patient = UUID.randomUUID();
        proprietaire().sql("INSERT INTO patient.patient (locataire_id, id, nom, prenom, nom_normalise, date_naissance, "
                + "etat_identite) VALUES (?, ?, 'Côté', 'Ève', 'COTE', DATE '1940-01-01', 'PROVISOIRE')").params(locataire, patient).update();
    }

    @Test
    void doitDeclarerUnDecesEtRefuserLeSecond() throws Exception {
        // Act
        ResultActions reponse = declarer(conseillere);

        // Assert
        reponse.andExpect(status().isCreated());
        lire(conseillere, deces()).andExpect(jsonPath("$.deces.cause").value("Choc septique"))
                .andExpect(jsonPath("$.deces.imputabilite").value("ATTRIBUABLE"))
                .andExpect(jsonPath("$.deces.installationId").value(installation))
                .andExpect(jsonPath("$.deces.date").value("2026-10-20"));
        declarer(conseillere).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("mortalite.deces-deja-declare"));
    }

    @Test
    void doitRetirerUnDecesUneSeuleFois() throws Exception {
        // Arrange
        String deces = idCree(declarer(conseillere));

        // Act
        ResultActions reponse = envoyer(conseillere, deces() + "/" + deces + "/retrait", "{}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, deces()).andExpect(jsonPath("$.deces").doesNotExist());
        envoyer(conseillere, deces() + "/" + deces + "/retrait", "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("mortalite.deces-deja-retire"));
    }

    @Test
    void doitSignalerLesErreursDeChamp() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, deces(), "{\"cause\": \" \"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("installationId"))
                .andExpect(jsonPath("$.erreurs[3].champ").value("imputabilite"));
    }

    @Test
    void doitRapporterLaMortaliteDeLaPeriode() throws Exception {
        // Arrange
        declarer(conseillere).andExpect(status().isCreated());

        // Act
        ResultActions reponse = lire(conseillere, RAPPORT + "&installationId=" + installation);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.totaux.deces").value(1))
                .andExpect(jsonPath("$.totaux.attribuables").value(1)).andExpect(jsonPath("$.totaux.associes").value(0))
                .andExpect(jsonPath("$.lignes.elements[0].deces.patientId").value(patient.toString()))
                .andExpect(jsonPath("$.lignes.elements[0].associe").value(false));
        lire(conseillere, "/api/v1/mortalite/rapport?debut=2026-10-31&fin=2026-10-01").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("fin"));
    }

    @Test
    void doitRefuserLeRapportDUneInstallationHorsPortee() throws Exception {
        // Arrange
        String limitee = Jetons.porteurLimite(locataire, UUID.fromString(installation), "mortalite.lire");

        // Act
        ResultActions reponse = lire(limitee, RAPPORT + "&installationId=" + UUID.randomUUID());

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("mortalite.installation-introuvable"));
    }

    @Test
    void doitIsolerLeTenantEtExigerLaPermissionDeDeclarer() throws Exception {
        // Arrange
        String deces = idCree(declarer(conseillere));
        UUID autreTenant = UUID.randomUUID();
        String intrus = Jetons.porteur(autreTenant, "mortalite.lire", "mortalite.declarer");

        // Act
        ResultActions reponse = lire(intrus, deces());

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("mortalite.patient-introuvable"));
        envoyer(intrus, deces() + "/" + deces + "/retrait", "{}").andExpect(status().isNotFound());
        lire(intrus, RAPPORT).andExpect(jsonPath("$.totaux.deces").value(0));
        declarer(Jetons.porteur(locataire, "mortalite.lire")).andExpect(status().isForbidden());
    }

    private ResultActions declarer(String jeton) throws Exception {
        return envoyer(jeton, deces(), "{\"installationId\": \"" + installation + "\", \"date\": \"2026-10-20\", "
                + "\"cause\": \"Choc septique\", \"imputabilite\": \"ATTRIBUABLE\"}");
    }

    private String deces() {
        return "/api/v1/patients/" + patient + "/deces";
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
