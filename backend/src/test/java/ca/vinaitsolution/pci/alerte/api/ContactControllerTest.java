package ca.vinaitsolution.pci.alerte.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-17 de bout en bout sur PostgreSQL réel : deux patients admis dans la même unité sont contacts l'un de l'autre (CA-1) ; le contact
 * mis sous suivi (CA-2) déclenche une alerte à son transfert (CA-3, via ST-05) ; autre tenant (CA-T) ; permissions (règle 5).
 */
class ContactControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String CONTACTS = "/api/v1/alertes/contacts";
    private static final String PERIODE = "&debut=2026-11-01T00:00:00&fin=2026-11-03T00:00:00";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "alerte.administrer");
    private final String conseillere = Jetons.porteur(locataire, "alerte.lire", "alerte.gerer");
    private final String lectrice = Jetons.porteur(locataire, "alerte.lire");
    private String installation;
    private String index;
    private String contact;
    private String epc;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        for (String unite : new String[] {"URG", "MED"}) {
            idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"" + unite
                    + "\", \"nom\": \"" + unite + "\"}"));
        }
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        recevoir(Hl7Fabrique.adt("A01", "ADT-1").texte("202611020800")).andExpect(jsonPath("$.statut").value("TRAITE"));
        recevoir(Hl7Fabrique.adt("A01", "ADT-2").identifiants("H-456^^^HULL^MR").visite("V-2002").texte("202611021000"))
                .andExpect(jsonPath("$.statut").value("TRAITE"));
        index = patientDeLaVisite("V-1001");
        contact = patientDeLaVisite("V-2002");
        String agents = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"agent-bmr\", \"libelles\": {\"fr-CA\": \"Agents\"}}"));
        epc = idCree(envoyer(administrateur, CATALOGUES + "/" + agents + "/valeurs", "{\"code\": \"EPC\", \"libelles\": {\"fr-CA\": "
                + "\"EPC\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        envoyer(administrateur, "/api/v1/alertes/parametres", "{\"catalogueAgentsId\": \"" + agents + "\"}")
                .andExpect(status().isNoContent());
    }

    @Test
    void doitTrouverLeContactPresentDansLaMemeUnite() throws Exception {
        // Act
        ResultActions reponse = lire(lectrice, CONTACTS + "?patient=" + index + PERIODE);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].patientId").value(contact)).andExpect(jsonPath("$[0].estSuivi").value(false))
                .andExpect(jsonPath("$[0].expositions[0].installationId").value(installation))
                .andExpect(jsonPath("$[0].expositions[0].debut").value("2026-11-02T10:00:00"))
                .andExpect(jsonPath("$[0].expositions[0].fin").value("2026-11-03T00:00:00"))
                .andExpect(jsonPath("$[0].minutes").value(840));
    }

    @Test
    void doitAlerterAuTransfertDUnContactMisSousSuivi() throws Exception {
        // Arrange
        mettreSousSuivi(conseillere).andExpect(status().isOk()).andExpect(jsonPath("$.crees").value(1));

        // Act
        recevoir(Hl7Fabrique.adt("A02", "ADT-3").identifiants("H-456^^^HULL^MR").visite("V-2002").unite("MED").texte("202611031000"));

        // Assert
        lire(conseillere, "/api/v1/alertes").andExpect(jsonPath("$.elements", hasSize(1)))
                .andExpect(jsonPath("$.elements[0].patientId").value(contact));
        lire(lectrice, CONTACTS + "?patient=" + index + PERIODE).andExpect(jsonPath("$[0].estSuivi").value(true));
    }

    @Test
    void doitNePasDupliquerUnSuiviExistant() throws Exception {
        // Arrange
        mettreSousSuivi(conseillere);

        // Act
        ResultActions reponse = mettreSousSuivi(conseillere);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.crees").value(0));
    }

    @Test
    void doitRefuserUnePeriodeInvalide() throws Exception {
        // Act
        ResultActions reponse = lire(lectrice, CONTACTS + "?patient=" + index + "&debut=2026-11-03T00:00:00&fin=2026-11-01T00:00:00");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("periode"));
    }

    @Test
    void doitReserverLaMiseSousSuiviALaGestion() throws Exception {
        // Act
        ResultActions reponse = mettreSousSuivi(lectrice);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitNeRienMontrerAUnAutreTenant() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "alerte.lire"), CONTACTS + "?patient=" + index + PERIODE);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    private ResultActions mettreSousSuivi(String jeton) throws Exception {
        return envoyer(jeton, CONTACTS + "/suivis", "{\"patients\": [\"" + contact + "\"], \"agentId\": \"" + epc
                + "\", \"debut\": \"2026-11-02\"}");
    }

    private String patientDeLaVisite(String visite) {
        return proprietaire().sql("SELECT patient_id::text FROM parcours.sejour WHERE locataire_id = :locataire AND numero_visite = :visite")
                .param("locataire", locataire).param("visite", visite).query(String.class).single();
    }

    private ResultActions recevoir(String contenu) throws Exception {
        return mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.recevoir"))
                .contentType(MediaType.TEXT_PLAIN).content(contenu));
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
