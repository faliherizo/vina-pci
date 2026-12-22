package ca.vinaitsolution.pci.audit.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MT-05 de bout en bout sur PostgreSQL réel : commandes de configuration journalisées par l'aspect (CA-1), refus et annulation
 * (CA-2), versions et écarts (CA-3), altération détectée (CA-4), export de preuve journalisé (CA-5), portée tenant (CA-T).
 */
class JournalConfigurationControllerTest extends IntegrationPostgres {

    private static final String JOURNAL = "/api/v1/audit/configuration";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer", "surveillance.lire",
            "surveillance.administrer", "analytique.lire", "analytique.administrer", "audit.configuration.lire",
            "audit.configuration.exporter");
    private final String sujet = Jetons.sujet("referentiel.lire", "referentiel.administrer", "surveillance.lire", "surveillance.administrer",
            "analytique.lire", "analytique.administrer", "audit.configuration.lire", "audit.configuration.exporter");

    @Test
    void doitJournaliserChaqueCommandeDeConfigurationDansLOrdre() throws Exception {
        // Arrange
        String catalogue = catalogue("programme");

        // Act
        valeur(catalogue, "SARM");

        // Assert
        lire(administrateur, JOURNAL).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].rang").value(2)).andExpect(jsonPath("$.elements[0].domaine").value("referentiel.valeur.creer"))
                .andExpect(jsonPath("$.elements[0].contenu['catalogue.valeur']").value(catalogue))
                .andExpect(jsonPath("$.elements[0].contenu['code']").value("SARM"))
                .andExpect(jsonPath("$.elements[0].contenu['locataire.valeur']").doesNotExist())
                .andExpect(jsonPath("$.elements[1].domaine").value("referentiel.catalogue.creer"))
                .andExpect(jsonPath("$.elements[1].objet").value(catalogue)).andExpect(jsonPath("$.elements[1].version").value(1))
                .andExpect(jsonPath("$.elements[1].acteur").value(sujet));
        lire(administrateur, JOURNAL + "?famille=referentiel.catalogue&debut=" + JourPlateforme.aujourdhui() + "&fin=" + JourPlateforme.aujourdhui())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitNeRienJournaliserPourUneCommandeRefuseeEtToutAnnulerSiLeJournalRefuse() throws Exception {
        // Arrange
        catalogue("programme");
        envoyer(administrateur, "/api/v1/referentiels/catalogues",
                "{\"code\": \"programme\", \"libelles\": {\"fr-CA\": \"Doublon\"}}").andExpect(status().isConflict());

        // Act
        ResultActions reponse = envoyer(administrateur, "/api/v1/analytique/indicateurs", "{\"code\": \"enorme\", \"libelles\": {\"fr-CA\": \""
                + "x".repeat(70_000) + "\"}, \"formule\": " + formule(catalogueProgrammes(), 1000) + "}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("audit.journal.contenu-trop-volumineux"));
        lire(administrateur, "/api/v1/analytique/indicateurs").andExpect(jsonPath("$", hasSize(0)));
        // Deux catalogues créés (le second sert au programme), aucun pour le doublon refusé.
        lire(administrateur, JOURNAL + "?famille=referentiel.catalogue").andExpect(jsonPath("$.total").value(2));
        lire(administrateur, JOURNAL + "?famille=referentiel.catalogue&objet= &acteur= ").andExpect(jsonPath("$.total").value(2));
        lire(administrateur, JOURNAL + "?famille=analytique").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitGarderToutesLesVersionsDUnIndicateurAvecLeursEcarts() throws Exception {
        // Arrange
        String programme = catalogueProgrammes();
        String indicateur = idCree(envoyer(administrateur, "/api/v1/analytique/indicateurs", "{\"code\": \"sarm-1000\", \"libelles\": "
                + "{\"fr-CA\": \"SARM\"}, \"formule\": " + formule(programme, 1000) + "}"));
        envoyer(administrateur, "/api/v1/analytique/indicateurs/" + indicateur + "/revision", formule(programme, 100))
                .andExpect(status().isNoContent());

        // Act
        envoyer(administrateur, "/api/v1/analytique/indicateurs/" + indicateur + "/revision", formule(programme, 10))
                .andExpect(status().isNoContent());

        // Assert
        lire(administrateur, JOURNAL + "/versions?famille=analytique.indicateur&objet=" + indicateur)
                .andExpect(jsonPath("$.elements", hasSize(3)))
                .andExpect(jsonPath("$.elements[0].entree.version").value(3))
                .andExpect(jsonPath("$.elements[0].ecarts[0].chemin").value("formule.multiplicateur"))
                .andExpect(jsonPath("$.elements[0].ecarts[0].avant").value("100"))
                .andExpect(jsonPath("$.elements[0].ecarts[0].apres").value("10"))
                .andExpect(jsonPath("$.elements[2].ecarts", hasSize(0)));
        lire(administrateur, JOURNAL + "/versions").andExpect(status().isBadRequest());
    }

    @Test
    void doitDetecterUneEntreeModifieeDirectementEnBase() throws Exception {
        // Arrange
        catalogue("programme");
        catalogue("etat-cas");
        lire(administrateur, JOURNAL + "/verification").andExpect(jsonPath("$.estIntegre").value(true)).andExpect(jsonPath("$.entrees").value(2));
        proprietaire().sql("UPDATE audit.entree_journal_configuration SET acteur = 'quelqu-un' WHERE locataire_id = :locataire AND rang = 1")
                .param("locataire", locataire).update();

        // Act
        ResultActions reponse = lire(administrateur, JOURNAL + "/verification");

        // Assert
        reponse.andExpect(jsonPath("$.estIntegre").value(false)).andExpect(jsonPath("$.premierRangAltere").value(1));
    }

    @Test
    void doitExporterLaPreuveEtJournaliserLExport() throws Exception {
        // Arrange
        catalogue("programme");
        String periode = "\"debut\": \"" + JourPlateforme.aujourdhui().minusDays(1) + "\", \"fin\": \"" + JourPlateforme.aujourdhui() + "\"";

        // Act
        ResultActions reponse = envoyer(administrateur, JOURNAL + "/exports", "{" + periode + ", \"format\": \"csv\"}");

        // Assert
        String csv = reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                containsString("journal-configuration-"))).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(csv).contains("\"chaine_integre\";\"true\"").contains("\"referentiel.catalogue.creer\"");
        envoyer(administrateur, JOURNAL + "/exports", "{" + periode + ", \"format\": \"json\"}").andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("application/json")));
        lire(administrateur, JOURNAL + "?famille=audit.journal").andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].objet").value("tenant"));
        envoyer(administrateur, JOURNAL + "/exports", "{}").andExpect(status().isBadRequest());
    }

    @Test
    void doitRespecterLesPermissionsEtLeTenant() throws Exception {
        // Arrange
        catalogue("programme");

        // Act
        ResultActions autreTenant = lire(Jetons.porteur(UUID.randomUUID(), "audit.configuration.lire"), JOURNAL);

        // Assert
        autreTenant.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        lire(Jetons.porteur(locataire, "referentiel.lire"), JOURNAL).andExpect(status().isForbidden());
        envoyer(Jetons.porteur(locataire, "audit.configuration.lire"), JOURNAL + "/exports", "{}").andExpect(status().isForbidden());
        lire(administrateur, JOURNAL + "?debut=2026-01-01&fin=2027-06-01").andExpect(status().isBadRequest());
    }

    private String catalogueProgrammes() throws Exception {
        String programmes = catalogue("programmes-surveillance");
        String programme = valeur(programmes, "SARM");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}")
                .andExpect(status().isNoContent());
        return programme;
    }

    private static String formule(String programme, int multiplicateur) {
        return "{\"programmeId\": \"" + programme + "\", \"etats\": [], \"denominateur\": \"PATIENTS_JOURS\", \"multiplicateur\": "
                + multiplicateur + "}";
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues", "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \""
                + code + "\"}}"));
    }

    private String valeur(String catalogue, String code) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/referentiels/catalogues/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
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
