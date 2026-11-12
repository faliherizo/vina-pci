package ca.vinaitsolution.pci.evenement.api;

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
 * MT-06 b de bout en bout sur PostgreSQL réel : formulaire créé puis publié par une autre personne (CA-3), événement saisi et relu
 * selon sa version (CA-1, CA-4), refus par champ (CA-2), autre tenant (CA-T), journalisation de la définition (MT-05).
 */
class EvenementControllerTest extends IntegrationPostgres {

    private static final String FORMULAIRES = "/api/v1/configuration/formulaires";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer", "referentiel.lire",
            "referentiel.administrer", "organisation.lire", "organisation.administrer", "configuration.administrer", "audit.configuration.lire",
            "configuration.formulaire.publier");
    private final String approbatrice = Jetons.porteur(locataire, "configuration.formulaire.publier");
    private final String conseillere = Jetons.porteur(locataire, "evenement.lire", "evenement.saisir");
    private String installation;
    private String patient;
    private String profond;
    private String formulaire;

    @BeforeEach
    void preparer() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"ADT-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        mvc.perform(post("/api/v1/integration/connecteurs/ADT-HULL/messages").header(HttpHeaders.AUTHORIZATION,
                Jetons.porteur(locataire, "integration.recevoir")).contentType(MediaType.TEXT_PLAIN)
                .content(Hl7Fabrique.adt("A01", "ADT-1").texte("202603100800")));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire").param("locataire", locataire)
                .query(String.class).single();
        String sites = idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues", "{\"code\": \"sites\", \"libelles\": {\"fr-CA\": \"Sites\"}}"));
        profond = idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues/" + sites + "/valeurs", "{\"code\": \"PROFOND\", "
                + "\"libelles\": {\"fr-CA\": \"Profond\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        formulaire = idCree(envoyer(administrateur, FORMULAIRES, "{\"code\": \"iso\", \"libelles\": {\"fr-CA\": \"Infection de site opératoire\"}, "
                + "\"champs\": [{\"code\": \"site\", \"libelles\": {\"fr-CA\": \"Site\"}, \"type\": \"LISTE\", \"estObligatoire\": true, "
                + "\"catalogueId\": \"" + sites + "\"}, {\"code\": \"delai\", \"libelles\": {\"fr-CA\": \"Délai\"}, \"type\": \"NOMBRE\", "
                + "\"minimum\": 0, \"maximum\": 90}]}"));
    }

    @Test
    void doitRefuserLaPublicationParLAuteurPuisLAccepterDUneAutrePersonne() throws Exception {
        // Arrange
        envoyer(administrateur, FORMULAIRES + "/" + formulaire + "/publication", "{}")
                .andExpect(status().isUnprocessableContent());

        // Act
        ResultActions reponse = envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(administrateur, FORMULAIRES).andExpect(jsonPath("$[0].versions[0].publiePar").exists());
        lire(conseillere, "/api/v1/evenements/formulaires").andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].champs[0].options[0].code").value("PROFOND"));
        lire(administrateur, "/api/v1/audit/configuration?famille=configuration.formulaire").andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void doitSaisirPuisRelireUnEvenementSelonSaVersion() throws Exception {
        // Arrange
        envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = saisir("{\"site\": \"" + profond + "\", \"delai\": \"5\"}");

        // Assert
        reponse.andExpect(status().isCreated());
        envoyer(administrateur, FORMULAIRES + "/" + formulaire + "/brouillon", "{\"champs\": [{\"code\": \"note\", \"libelles\": "
                + "{\"fr-CA\": \"Note\"}, \"type\": \"TEXTE\"}]}").andExpect(status().isNoContent());
        envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}").andExpect(status().isNoContent());
        lire(conseillere, "/api/v1/patients/" + patient + "/evenements").andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].version").value(1))
                .andExpect(jsonPath("$.elements[0].formulaire.champs", hasSize(2)))
                .andExpect(jsonPath("$.elements[0].valeurs.delai").value("5"))
                .andExpect(jsonPath("$.elements[0].valeursDeListe['" + profond + "'].code").value("PROFOND"));
    }

    @Test
    void doitRefuserUnEvenementInvalideParChampEtCacherLAutreTenant() throws Exception {
        // Arrange
        envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = saisir("{\"delai\": \"120\", \"site\": null}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("valeurs.site"))
                .andExpect(jsonPath("$.erreurs[1].champ").value("valeurs.delai"));
        lire(Jetons.porteur(UUID.randomUUID(), "evenement.lire"), "/api/v1/patients/" + patient + "/evenements").andExpect(status().isNotFound());
        envoyer(Jetons.porteur(locataire, "evenement.lire"), "/api/v1/patients/" + patient + "/evenements", "{}").andExpect(status().isForbidden());
        envoyer(administrateur, FORMULAIRES, "{\"code\": \"iso\", \"libelles\": {\"fr-CA\": \"Doublon\"}, \"champs\": [{\"code\": \"a\", "
                + "\"libelles\": {\"fr-CA\": \"A\"}, \"type\": \"DATE\"}]}").andExpect(status().isConflict());
        envoyer(administrateur, FORMULAIRES, "{\"champs\": [null]}").andExpect(status().isBadRequest());
    }

    private ResultActions saisir(String valeurs) throws Exception {
        return envoyer(conseillere, "/api/v1/patients/" + patient + "/evenements", "{\"formulaireId\": \"" + formulaire + "\", "
                + "\"installationId\": \"" + installation + "\", \"moment\": \"2026-03-11T09:00:00\", \"valeurs\": " + valeurs + "}");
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
