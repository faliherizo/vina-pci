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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-19 de bout en bout sur PostgreSQL réel : formulaire « Complication DACD » publié par une autre personne que son autrice, trois
 * complications saisies dans la fiche (CA-1), période vide (CA-2), refus (CA-3), permission, autre tenant (CA-T).
 */
class RapportEvenementsControllerTest extends IntegrationPostgres {

    private static final String FORMULAIRES = "/api/v1/configuration/formulaires";
    private static final String RAPPORT = "/api/v1/evenements/rapport";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer", "referentiel.lire",
            "referentiel.administrer", "organisation.lire", "organisation.administrer", "configuration.administrer");
    private final String approbatrice = Jetons.porteur(locataire, "configuration.formulaire.publier");
    private final String conseillere = Jetons.porteur(locataire, "evenement.lire", "evenement.saisir");
    private String installation;
    private String patient;
    private String formulaire;
    private String colectomie;
    private String deces;

    @BeforeEach
    void preparer() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", \"caracteresVisibles\": 2, "
                + "\"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations", "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"ADT-HULL\", \"nom\": \"ADT\", \"systemeSource\": \"CLINIBASE\", "
                + "\"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        mvc.perform(post("/api/v1/integration/connecteurs/ADT-HULL/messages").header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire,
                "integration.recevoir")).contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202603100800")));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire").param("locataire", locataire)
                .query(String.class).single();
        String types = idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues", "{\"code\": \"type-complication\", \"libelles\": {\"fr-CA\": "
                + "\"Types de complication\"}}"));
        colectomie = valeur(types, "COLECTOMIE");
        deces = valeur(types, "DECES");
        formulaire = idCree(envoyer(administrateur, FORMULAIRES, "{\"code\": \"complication-dacd\", \"libelles\": {\"fr-CA\": \"Complication DACD\"}, "
                + "\"champs\": [{\"code\": \"type\", \"libelles\": {\"fr-CA\": \"Type de complication\"}, \"type\": \"LISTE\", \"estObligatoire\": true, "
                + "\"catalogueId\": \"" + types + "\"}]}"));
        envoyer(approbatrice, FORMULAIRES + "/" + formulaire + "/publication", "{}").andExpect(status().isNoContent());
        saisir(colectomie, "2026-03-11T09:00:00");
        saisir(colectomie, "2026-03-15T09:00:00");
        saisir(deces, "2026-03-20T09:00:00");
    }

    @Test
    void doitRepartirLesComplicationsParTypeAvecLeurDetail() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, rapport("&debut=2026-03-01&fin=2026-03-31"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.repartition[0].valeur").value(colectomie)).andExpect(jsonPath("$.repartition[0].nombre").value(2))
                .andExpect(jsonPath("$.repartition[1].valeur").value(deces)).andExpect(jsonPath("$.repartition[1].nombre").value(1))
                .andExpect(jsonPath("$.elements[0].valeur").value(deces)).andExpect(jsonPath("$.elements[0].patientId").value(patient));
    }

    @Test
    void doitRendreUnRapportVideSurUnePeriodeSansEvenement() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, rapport("&debut=2026-01-01&fin=2026-01-31"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0)).andExpect(jsonPath("$.repartition").isEmpty());
    }

    @Test
    void doitRefuserUnePeriodeDePlusDe366Jours() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, rapport("&debut=2025-01-01&fin=2026-03-31"));

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("periode"));
    }

    @Test
    void doitExigerLaPermissionDeLecture() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "patient.lire"), rapport("&debut=2026-03-01&fin=2026-03-31"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRendreUnRapportVideHorsDeLaPorteeDeLecture() throws Exception {
        // Arrange
        String lectriceDAilleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "evenement.lire");

        // Act
        ResultActions reponse = lire(lectriceDAilleurs, rapport("&debut=2026-03-01&fin=2026-03-31"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0)).andExpect(jsonPath("$.repartition").isEmpty());
    }

    @Test
    void doitNeRienCompterDansUnAutreTenant() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "evenement.lire"), rapport("&debut=2026-03-01&fin=2026-03-31"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    private String rapport(String periode) {
        return RAPPORT + "?formulaireId=" + formulaire + "&champ=type&installationId=" + installation + periode;
    }

    private void saisir(String type, String moment) throws Exception {
        envoyer(conseillere, "/api/v1/patients/" + patient + "/evenements", "{\"formulaireId\": \"" + formulaire + "\", \"installationId\": \""
                + installation + "\", \"moment\": \"" + moment + "\", \"valeurs\": {\"type\": \"" + type + "\"}}").andExpect(status().isCreated());
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues/" + catalogue + "/valeurs", "{\"code\": \"" + code + "\", \"libelles\": "
                + "{\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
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
