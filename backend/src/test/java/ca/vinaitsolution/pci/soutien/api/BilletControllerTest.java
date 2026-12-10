package ca.vinaitsolution.pci.soutien.api;

import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Base64;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-68 côté tenant, de bout en bout sur PostgreSQL réel : signalement avec capture (CA-1), échéances (CA-2), suivi de ses
 * propres billets (CA-3) ; le billet d'une autre personne ou d'un autre tenant est introuvable (CA-T).
 */
class BilletControllerTest extends IntegrationPostgres {

    static final String BILLETS = "/api/v1/soutien/billets";
    private final UUID locataire = UUID.randomUUID();
    private final String demandeuse = Jetons.porteur(locataire, "surveillance.lire");
    private final String collegue = Jetons.porteur(locataire, "patient.lire");

    @Test
    void doitOuvrirUnBilletAvecSaCaptureEtSesEcheances() throws Exception {
        // Act
        ResultActions reponse = signaler(demandeuse, corps("P1", SoutienFabrique.PNG, true));

        // Assert
        String id = JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
        lire(demandeuse, BILLETS + "/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.priorite").value("P1"))
                .andExpect(jsonPath("$.statut").value("NOUVEAU")).andExpect(jsonPath("$.aCapture").value(true))
                .andExpect(jsonPath("$.echeancePriseEnCharge").isNotEmpty()).andExpect(jsonPath("$.estEnRetard").value(false))
                .andExpect(jsonPath("$.messages", hasSize(0))).andExpect(jsonPath("$.locataireCode").doesNotExist());
        lire(demandeuse, BILLETS + "/" + id + "/capture").andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/png"))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(content().bytes(SoutienFabrique.PNG));
    }

    @Test
    void doitRefuserUnSignalementSansConsentementNiAttestation() throws Exception {
        // Act
        ResultActions reponse = signaler(demandeuse, corps("P2", SoutienFabrique.PNG, false));

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[*].code").value(org.hamcrest.Matchers.containsInAnyOrder(
                        "soutien.consentement-requis", "soutien.attestation-capture-requise")));
    }

    @Test
    void doitRefuserUneCaptureQuiNEstPasDuBase64() throws Exception {
        // Act
        ResultActions reponse = signaler(demandeuse, "{\"titre\": \"t\", \"description\": \"d\", \"priorite\": \"P3\", \"ecran\": \"/\","
                + " \"capture\": \"%%%\", \"typeCapture\": \"image/png\", \"consentementEnvoi\": true, \"attestationCapture\": true}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("soutien.capture-invalide"));
    }

    @Test
    void doitListerSesBilletsEtRepondreSurLeSien() throws Exception {
        // Arrange
        String id = idCree(signaler(demandeuse, corps("P4", null, true)));
        signaler(collegue, corps("P4", null, true)).andExpect(status().isCreated());

        // Act
        ResultActions reponse = envoyer(demandeuse, BILLETS + "/" + id + "/messages", "{\"texte\": \"Toujours vide ce matin.\"}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(demandeuse, BILLETS).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].id").value(id));
        lire(demandeuse, BILLETS + "/" + id).andExpect(jsonPath("$.messages[0].auteur").value("DEMANDEUR"))
                .andExpect(jsonPath("$.messages[0].texte").value("Toujours vide ce matin."));
    }

    @Test
    void doitTenirPourIntrouvableLeBilletDUneCollegue() throws Exception {
        // Arrange
        String id = idCree(signaler(demandeuse, corps("P3", SoutienFabrique.JPEG, true)));

        // Act
        ResultActions reponse = lire(collegue, BILLETS + "/" + id);

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("soutien.billet-introuvable"));
        lire(collegue, BILLETS + "/" + id + "/capture").andExpect(status().isNotFound());
        envoyer(collegue, BILLETS + "/" + id + "/messages", "{\"texte\": \"Intrusion\"}").andExpect(status().isNotFound());
    }

    @Test
    void doitTenirPourIntrouvableLeBilletDUnAutreTenant() throws Exception {
        // Arrange
        String id = idCree(signaler(demandeuse, corps("P3", null, true)));
        String voisin = Jetons.porteur(UUID.randomUUID(), "surveillance.lire");

        // Act
        ResultActions reponse = lire(voisin, BILLETS + "/" + id);

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitRefuserLaFileDeLEditeurAUneSessionDeTenant() throws Exception {
        // Act
        ResultActions reponse = lire(demandeuse, "/api/v1/plateforme/billets");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    static String corps(String priorite, byte[] capture, boolean consentements) {
        String image = capture == null ? "null" : "\"" + Base64.getEncoder().encodeToString(capture) + "\"";
        String type = capture == null ? "null" : capture[0] == (byte) 0x89 ? "\"image/png\"" : "\"image/jpeg\"";
        return "{\"titre\": \"La liste des cas est vide\", \"description\": \"Page blanche après le filtre par unité.\","
                + " \"priorite\": \"" + priorite + "\", \"ecran\": \"/surveillance/cas\", \"capture\": " + image
                + ", \"typeCapture\": " + type + ", \"consentementEnvoi\": " + consentements + ", \"attestationCapture\": "
                + consentements + "}";
    }

    private ResultActions signaler(String jeton, String corps) throws Exception {
        return envoyer(jeton, BILLETS, corps);
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
