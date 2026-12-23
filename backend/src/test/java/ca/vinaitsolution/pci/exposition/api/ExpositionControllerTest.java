package ca.vinaitsolution.pci.exposition.api;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-03 bis de bout en bout sur PostgreSQL réel : exposition déclarée et retirée dans la fiche (CA-1, CA-2), dénominateurs de mars
 * (patients-jours du séjour ADT, jours-ventilateur, interventions : CA-3), portée (CA-5), autre tenant (CA-T), critère d'exposition
 * d'une définition (règle 5) ; chirurgien choisi dans le catalogue désigné et nommé par sa valeur (ST-37).
 */
class ExpositionControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String PARAMETRES = "/api/v1/expositions/parametres";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "exposition.administrer", "surveillance.lire", "surveillance.administrer");
    private final String conseillere = Jetons.porteur(locataire, "exposition.lire", "exposition.gerer");
    private String installation;
    private String patient;
    private String ventilateur;
    private String intervention;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.recevoir"))
                .contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202603100800")))
                .andExpect(jsonPath("$.statut").value("TRAITE"));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String types = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"types-exposition\", \"libelles\": {\"fr-CA\": \"Types\"}}"));
        ventilateur = valeur(types, "VENTILATEUR");
        intervention = valeur(types, "INTERVENTION");
        envoyer(administrateur, PARAMETRES + "/catalogue", "{\"catalogueTypesId\": \"" + types + "\"}").andExpect(status().isNoContent());
        envoyer(administrateur, PARAMETRES + "/denombrements", "{\"denombrements\": [{\"typeId\": \"" + ventilateur
                + "\", \"mode\": \"JOURS\"}, {\"typeId\": \"" + intervention + "\", \"mode\": \"EVENEMENTS\"}]}")
                .andExpect(status().isNoContent());
    }

    @Test
    void doitDeclarerPuisRetirerUneExpositionUneSeuleFois() throws Exception {
        // Arrange
        String exposition = idCree(declarer(conseillere, installation));

        // Act
        ResultActions reponse = retirer(exposition, "2026-03-13T07:00:00");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, expositions()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].typeId").value(ventilateur))
                .andExpect(jsonPath("$.elements[0].provenance").value("SAISIE"))
                .andExpect(jsonPath("$.elements[0].fin").value("2026-03-13T07:00:00"))
                .andExpect(jsonPath("$.elements[0].declarePar").value(Jetons.sujet("exposition.lire", "exposition.gerer")));
        retirer(exposition, "2026-03-14T07:00:00").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("exposition.deja-retiree"));
    }

    @Test
    void doitConserverLeChirurgienDuCatalogueEtLeNommerParSaValeur() throws Exception {
        // Arrange
        String roy = chirurgien("C100", "Dre Roy");
        String corps = "{\"typeId\": \"" + ventilateur + "\", \"installationId\": \"" + installation + "\", \"debut\": \"2026-03-10T09:00:00\", "
                + "\"chirurgienId\": \"" + roy + "\", \"typeChirurgie\": \"HANCHE\"}";

        // Act
        ResultActions reponse = envoyer(conseillere, expositions(), corps);

        // Assert
        reponse.andExpect(status().isCreated());
        lire(conseillere, expositions()).andExpect(jsonPath("$.elements[0].precisions.chirurgienCode").value("C100"))
                .andExpect(jsonPath("$.elements[0].precisions.chirurgienNom").value("Dre Roy"))
                .andExpect(jsonPath("$.elements[0].precisions.typeChirurgie").value("HANCHE"));
        lire(conseillere, PARAMETRES).andExpect(jsonPath("$.catalogueChirurgiensId").isNotEmpty())
                .andExpect(jsonPath("$.chirurgiens[0].code").value("C100"));
        assertThat(proprietaire().sql("SELECT COUNT(*) FROM information_schema.columns WHERE "
                + "table_schema = 'exposition' AND table_name = 'exposition' AND column_name = 'chirurgien_nom'").query(Long.class).single())
                .isZero();
    }

    @Test
    void doitRefuserUnChirurgienHorsDuCatalogueDesigneSurSonChamp() throws Exception {
        // Arrange
        String autre = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"autres\", \"libelles\": {\"fr-CA\": \"Autres\"}}"));
        chirurgien("C100", "Dre Roy");
        String horsCatalogue = valeur(autre, "C200");

        // Act
        ResultActions reponse = envoyer(conseillere, expositions(), "{\"typeId\": \"" + ventilateur + "\", \"installationId\": \""
                + installation + "\", \"debut\": \"2026-03-10T09:00:00\", \"chirurgienId\": \"" + horsCatalogue + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("chirurgienId"))
                .andExpect(jsonPath("$.erreurs[0].code").value("exposition.chirurgien-inconnu"));
    }

    @Test
    void doitRefuserUnePrecisionTropLongueSurSonChamp() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, expositions(), "{\"typeId\": \"" + ventilateur + "\", \"installationId\": \""
                + installation + "\", \"debut\": \"2026-03-10T09:00:00\", \"typeChirurgie\": \"" + "X".repeat(21) + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("typeChirurgie"))
                .andExpect(jsonPath("$.erreurs[0].code").value("exposition.precision-invalide"));
    }

    @Test
    void doitCalculerLesDenominateursDeMars() throws Exception {
        // Arrange
        retirer(idCree(declarer(conseillere, installation)), "2026-03-13T07:00:00").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(conseillere, denominateurs(installation));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.patientsJours").value(22))
                .andExpect(jsonPath("$.valeurs", hasSize(2)))
                .andExpect(jsonPath("$.valeurs[?(@.typeId == '" + ventilateur + "')].valeur").value(3))
                .andExpect(jsonPath("$.valeurs[?(@.typeId == '" + intervention + "')].valeur").value(0));
        lire(conseillere, "/api/v1/expositions/denominateurs?installationId=" + installation).andExpect(status().isBadRequest());
    }

    @Test
    void doitRespecterLaPorteeEtLeTenant() throws Exception {
        // Arrange
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "exposition.lire", "exposition.gerer");

        // Act
        ResultActions reponse = lire(ailleurs, denominateurs(installation));

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("exposition.installation.introuvable"));
        declarer(ailleurs, installation).andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("installationId"));
        lire(Jetons.porteur(UUID.randomUUID(), "exposition.lire"), expositions()).andExpect(status().isNotFound());
        envoyer(conseillere, "/api/v1/patients/" + UUID.randomUUID() + "/expositions", "{}").andExpect(status().isNotFound());
    }

    @Test
    void doitPublierLesParametresEtRefuserUnePermissionManquante() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, PARAMETRES);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.types", hasSize(2))).andExpect(jsonPath("$.denombrements", hasSize(2)))
                .andExpect(jsonPath("$.catalogues[0].code").isString());
        envoyer(conseillere, PARAMETRES + "/catalogue", "{}").andExpect(status().isForbidden());
        envoyer(Jetons.porteur(locataire, "exposition.lire"), expositions(), "{}").andExpect(status().isForbidden());
        envoyer(administrateur, PARAMETRES + "/denombrements", "{\"denombrements\": [{\"typeId\": \"" + ventilateur
                + "\", \"mode\": \"HEURES\"}, null]}").andExpect(status().isBadRequest());
    }

    @Test
    void doitEnregistrerUnCritereDExpositionDansUneDefinition() throws Exception {
        // Arrange
        String programmes = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"programme\", \"libelles\": {\"fr-CA\": \"P\"}}"));
        String pav = valeur(programmes, "PAV");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        String definition = idCree(envoyer(administrateur, "/api/v1/surveillance/definitions", "{\"code\": \"pav-48h\", "
                + "\"libelles\": {\"fr-CA\": \"PAV\"}, \"programmeId\": \"" + pav + "\"}"));

        // Act
        ResultActions reponse = envoyer(administrateur, "/api/v1/surveillance/definitions/" + definition + "/versions",
                "{\"criteres\": [{\"type\": \"EXPOSITION\", \"valeurs\": [\"" + ventilateur + "\"], \"heures\": 48, \"heuresRetrait\": 24}]}");

        // Assert
        reponse.andExpect(status().is2xxSuccessful());
        lire(administrateur, "/api/v1/surveillance/definitions").andExpect(jsonPath("$[0].versions[0].criteres[0].type").value("EXPOSITION"))
                .andExpect(jsonPath("$[0].versions[0].criteres[0].heuresRetrait").value(24));
        lire(administrateur, "/api/v1/surveillance/parametres").andExpect(jsonPath("$.valeurs.expositions", hasSize(2)));
    }

    private ResultActions declarer(String jeton, String lieu) throws Exception {
        return envoyer(jeton, expositions(), "{\"typeId\": \"" + ventilateur + "\", \"installationId\": \"" + lieu
                + "\", \"debut\": \"2026-03-10T09:00:00\"}");
    }

    private ResultActions retirer(String exposition, String fin) throws Exception {
        return envoyer(conseillere, expositions() + "/" + exposition + "/retrait", "{\"fin\": \"" + fin + "\"}");
    }

    private String expositions() {
        return "/api/v1/patients/" + patient + "/expositions";
    }

    private static String denominateurs(String lieu) {
        return "/api/v1/expositions/denominateurs?installationId=" + lieu + "&debut=2026-03-01&fin=2026-03-31";
    }

    /** ST-37 : catalogue des chirurgiens désigné dans le référentiel (rôle {@code exposition.chirurgien}), une valeur nommée. */
    private String chirurgien(String code, String nom) throws Exception {
        String catalogue = idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"chirurgiens\", \"libelles\": {\"fr-CA\": \"Chirurgiens\"}}"));
        envoyer(administrateur, "/api/v1/referentiels/designations", "{\"role\": \"exposition.chirurgien\", \"catalogueId\": \"" + catalogue
                + "\"}").andExpect(status().is2xxSuccessful());
        return idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + nom + "\", \"en-CA\": \"" + nom + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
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
