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
 * ST-05 de bout en bout sur PostgreSQL réel : un portage déclaré, puis un transfert ADT reçu, crée une alerte dans la même unité de
 * travail (CA-1, CA-5), une seule même rejouée ; accusé (CA-3), portée (CA-6), levée (règle 6), autre tenant (CA-T).
 */
class AlerteControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String ALERTES = "/api/v1/alertes";
    private static final String TRANSFERT = "202611031000";
    private static final String URGENCE = "202611101400";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "alerte.administrer");
    private final String conseillere = Jetons.porteur(locataire, "alerte.lire", "alerte.accuser", "alerte.gerer");
    private String installation;
    private String patient;
    private String epc;
    private String negativation;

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
        recevoir(Hl7Fabrique.adt("A01", "ADT-1").texte()).andExpect(jsonPath("$.statut").value("TRAITE"));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String agents = catalogue("agent-bmr");
        epc = valeur(agents, "EPC");
        String motifs = catalogue("motif-fin-portage");
        negativation = valeur(motifs, "NEGATIVATION");
        envoyer(administrateur, ALERTES + "/parametres", "{\"catalogueAgentsId\": \"" + agents + "\", \"catalogueMotifsFinId\": \""
                + motifs + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitEmettreUneSeuleAlerteAuTransfertDUnPorteurMemeRejoue() throws Exception {
        // Arrange
        declarerPortage().andExpect(status().isCreated());
        recevoir(Hl7Fabrique.adt("A02", "ADT-2").unite("MED").texte(TRANSFERT)).andExpect(jsonPath("$.statut").value("TRAITE"));

        // Act
        recevoir(Hl7Fabrique.adt("A02", "ADT-3").unite("MED").texte(TRANSFERT));

        // Assert
        lire(conseillere, ALERTES).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].installationId").value(installation))
                .andExpect(jsonPath("$.elements[0].patientId").value(patient))
                .andExpect(jsonPath("$.elements[0].agentId").value(epc))
                .andExpect(jsonPath("$.elements[0].nature").value("TRANSFERT"));
    }

    /** ST-71, CA-2 : un porteur connu inscrit à l'urgence (ADT^A04, Medurge par eClinibase) déclenche l'alerte dès son arrivée. */
    @Test
    void doitEmettreUneAlerteALInscriptionDUnPorteurALUrgence() throws Exception {
        // Arrange
        declarerPortage().andExpect(status().isCreated());
        recevoir(Hl7Fabrique.adt("A03", "ADT-2").texte(TRANSFERT)).andExpect(jsonPath("$.statut").value("TRAITE"));

        // Act
        recevoir(Hl7Fabrique.adt("A04", "ADT-3").visite("V-2002").texte(URGENCE)).andExpect(jsonPath("$.statut").value("TRAITE"));

        // Assert
        lire(conseillere, ALERTES).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].patientId").value(patient))
                .andExpect(jsonPath("$.elements[0].nature").value("ADMISSION"));
    }

    @Test
    void doitAccuserUneAlerteQuiQuitteAlorsLaFile() throws Exception {
        // Arrange
        String alerte = alerteEmise();

        // Act
        ResultActions reponse = envoyer(conseillere, ALERTES + "/" + alerte + "/accuse", "{}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, ALERTES).andExpect(jsonPath("$.total").value(0));
        lire(conseillere, ALERTES + "?enAttente=false").andExpect(jsonPath("$.elements[0].accusePar")
                .value(Jetons.sujet("alerte.lire", "alerte.accuser", "alerte.gerer")));
        envoyer(conseillere, ALERTES + "/" + alerte + "/accuse", "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("alerte.deja-accusee"));
    }

    @Test
    void doitCacherLAlerteHorsDeLaPorteeEtDuTenant() throws Exception {
        // Arrange
        String alerte = alerteEmise();
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "alerte.lire", "alerte.accuser");

        // Act
        ResultActions reponse = lire(ailleurs, ALERTES);

        // Assert
        reponse.andExpect(jsonPath("$.total").value(0));
        envoyer(ailleurs, ALERTES + "/" + alerte + "/accuse", "{}").andExpect(status().isNotFound());
        lire(Jetons.porteur(UUID.randomUUID(), "alerte.lire"), ALERTES).andExpect(jsonPath("$.total").value(0));
        lire(Jetons.porteurLimite(locataire, UUID.fromString(installation), "alerte.lire"), ALERTES)
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitNEmettreAucuneAlerteApresLaLeveeDuPortage() throws Exception {
        // Arrange
        String portage = idCree(declarerPortage());
        envoyer(conseillere, portages() + "/" + portage + "/levee", "{\"fin\": \"2026-10-20\", \"motifFinId\": \"" + negativation
                + "\"}").andExpect(status().isNoContent());

        // Act
        recevoir(Hl7Fabrique.adt("A02", "ADT-2").unite("MED").texte(TRANSFERT));

        // Assert
        lire(conseillere, ALERTES).andExpect(jsonPath("$.total").value(0));
        lire(conseillere, portages()).andExpect(jsonPath("$.elements", hasSize(1)))
                .andExpect(jsonPath("$.elements[0].fin").value("2026-10-20"))
                .andExpect(jsonPath("$.elements[0].motifFinId").value(negativation));
        envoyer(conseillere, portages() + "/" + portage + "/levee", "{\"fin\": \"2026-10-21\", \"motifFinId\": \"" + negativation
                + "\"}").andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("alerte.portage.deja-leve"));
    }

    @Test
    void doitRefuserUnPortageCitantUnCasInconnu() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, portages(), "{\"agentId\": \"" + epc + "\", \"debut\": \"2026-10-01\", "
                + "\"casId\": \"" + UUID.randomUUID() + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("casId"));
        envoyer(conseillere, "/api/v1/patients/" + UUID.randomUUID() + "/portages", "{}").andExpect(status().isNotFound());
    }

    @Test
    void doitPublierLesValeursDesCataloguesDesignes() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, ALERTES + "/parametres");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.agents[0].id").value(epc))
                .andExpect(jsonPath("$.motifsFin[0].id").value(negativation))
                .andExpect(jsonPath("$.catalogues[0].code").isString());
    }

    @Test
    void doitRefuserUnePermissionManquante() throws Exception {
        // Arrange
        String lecteur = Jetons.porteur(locataire, "alerte.lire");

        // Act
        ResultActions reponse = envoyer(lecteur, portages(), "{}");

        // Assert
        reponse.andExpect(status().isForbidden());
        envoyer(lecteur, ALERTES + "/" + UUID.randomUUID() + "/accuse", "{}").andExpect(status().isForbidden());
        envoyer(conseillere, ALERTES + "/parametres", "{}").andExpect(status().isForbidden());
    }

    private String alerteEmise() throws Exception {
        declarerPortage().andExpect(status().isCreated());
        recevoir(Hl7Fabrique.adt("A02", "ADT-2").unite("MED").texte(TRANSFERT));
        return JsonPath.read(lire(conseillere, ALERTES).andReturn().getResponse().getContentAsString(), "$.elements[0].id");
    }

    private ResultActions declarerPortage() throws Exception {
        return envoyer(conseillere, portages(), "{\"agentId\": \"" + epc + "\", \"debut\": \"2026-10-01\"}");
    }

    private String portages() {
        return "/api/v1/patients/" + patient + "/portages";
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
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
