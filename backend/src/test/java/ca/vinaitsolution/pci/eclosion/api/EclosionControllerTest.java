package ca.vinaitsolution.pci.eclosion.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-06 de bout en bout sur PostgreSQL réel : signal sans création (CA-1), rattachement justifié (CA-2), clôture refusée avant le
 * dernier cas (CA-3), fiche avec ligne du temps et courbe (CA-4), portée (CA-5), numéro unique (CA-6), autre tenant (CA-T).
 */
class EclosionControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String ECLOSIONS = "/api/v1/eclosions";
    private static final LocalDate AUJOURDHUI = JourPlateforme.aujourdhui();
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "surveillance.lire", "surveillance.administrer", "surveillance.declarer", "eclosion.administrer");
    private final String conseillere = Jetons.porteur(locataire, "eclosion.lire", "eclosion.gerer");
    private String installation;
    private String patient;
    private String programme;
    private String categorie;
    private String mesure;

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
                .contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202601010800")));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String programmes = catalogue("programme");
        programme = valeur(programmes, "GASTRO");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        String categories = catalogue("categorie-eclosion");
        categorie = valeur(categories, "COURTE-DUREE");
        String mesures = catalogue("mesure-eclosion");
        mesure = valeur(mesures, "ISOLEMENT");
        envoyer(administrateur, ECLOSIONS + "/parametres/catalogues", "{\"catalogueCategoriesId\": \"" + categories
                + "\", \"catalogueMesuresId\": \"" + mesures + "\", \"catalogueProgrammesId\": \"" + programmes + "\"}")
                .andExpect(status().isNoContent());
        envoyer(administrateur, ECLOSIONS + "/parametres/signaux", "{\"regles\": [{\"programmeId\": \"" + programme
                + "\", \"seuil\": 3, \"fenetreJours\": 2}]}").andExpect(status().isNoContent());
    }

    @Test
    void doitProposerUneInvestigationSansCreerDEclosion() throws Exception {
        // Arrange
        cas(AUJOURDHUI);
        cas(AUJOURDHUI.minusDays(1));
        cas(AUJOURDHUI);

        // Act
        ResultActions reponse = lire(conseillere, ECLOSIONS + "/signaux");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].installationId").value(installation)).andExpect(jsonPath("$[0].cas", hasSize(3)))
                .andExpect(jsonPath("$[0].seuil").value(3));
        lire(conseillere, ECLOSIONS).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRattacherUnCasAvecSaJustificationEtLeRetirerDuSignal() throws Exception {
        // Arrange
        String premier = cas(AUJOURDHUI);
        cas(AUJOURDHUI);
        cas(AUJOURDHUI);
        String eclosion = ouvrir("ECL-2026-001");

        // Act
        ResultActions reponse = rattacher(eclosion, premier, "Même unité, même semaine");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, ECLOSIONS + "/" + eclosion).andExpect(status().isOk())
                .andExpect(jsonPath("$.cas[0].casId").value(premier)).andExpect(jsonPath("$.cas[0].patientId").value(patient))
                .andExpect(jsonPath("$.cas[0].justification").value("Même unité, même semaine"))
                .andExpect(jsonPath("$.cas[0].rattachePar").value(Jetons.sujet("eclosion.lire", "eclosion.gerer")))
                .andExpect(jsonPath("$.version").value(1));
        lire(conseillere, ECLOSIONS + "/signaux").andExpect(jsonPath("$", hasSize(0)));
        rattacher(eclosion, premier, "Encore").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("eclosion.cas.deja-rattache"));
    }

    @Test
    void doitRefuserUneClotureAnterieureAuDernierCas() throws Exception {
        // Arrange
        String eclosion = ouvrir("ECL-2026-002");
        rattacher(eclosion, cas(AUJOURDHUI.minusDays(1)), "Index").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = cloturer(eclosion, AUJOURDHUI.minusDays(2));

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("eclosion.cloture.anterieure-dernier-cas"));
        cloturer(eclosion, AUJOURDHUI).andExpect(status().isNoContent());
        rattacher(eclosion, cas(AUJOURDHUI), "Tardif").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("eclosion.cloturee"));
        lire(conseillere, ECLOSIONS + "?ouvertes=true").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitPresenterLaCourbeEpidemiqueJoursSansCasCompris() throws Exception {
        // Arrange
        String eclosion = ouvrir("ECL-2026-003");
        rattacher(eclosion, cas(AUJOURDHUI), "Troisième").andExpect(status().isNoContent());
        rattacher(eclosion, cas(AUJOURDHUI.minusDays(2)), "Index").andExpect(status().isNoContent());
        rattacher(eclosion, cas(AUJOURDHUI.minusDays(2)), "Second").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(conseillere, ECLOSIONS + "/" + eclosion);

        // Assert
        reponse.andExpect(jsonPath("$.courbe", hasSize(3))).andExpect(jsonPath("$.courbe[0].nombre").value(2))
                .andExpect(jsonPath("$.courbe[1].nombre").value(0)).andExpect(jsonPath("$.courbe[2].nombre").value(1))
                .andExpect(jsonPath("$.cas[2].justification").value("Troisième"))
                .andExpect(jsonPath("$.eclosion.nombreCas").value(3)).andExpect(jsonPath("$.mesures[0]").value(mesure));
    }

    @Test
    void doitCacherLEclosionHorsDeLaPorteeEtDuTenant() throws Exception {
        // Arrange
        String eclosion = ouvrir("ECL-2026-004");
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "eclosion.lire", "eclosion.gerer");

        // Act
        ResultActions reponse = lire(ailleurs, ECLOSIONS);

        // Assert
        reponse.andExpect(jsonPath("$.total").value(0));
        lire(ailleurs, ECLOSIONS + "/" + eclosion).andExpect(status().isNotFound());
        rattacherEnTantQue(ailleurs, eclosion, cas(AUJOURDHUI)).andExpect(status().isNotFound());
        lire(Jetons.porteur(UUID.randomUUID(), "eclosion.lire"), ECLOSIONS + "/" + eclosion).andExpect(status().isNotFound());
        lire(Jetons.porteurLimite(locataire, UUID.fromString(installation), "eclosion.lire"), ECLOSIONS)
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].numero").value("ECL-2026-004"));
    }

    @Test
    void doitRefuserUnNumeroDejaUtiliseEtUneSaisieIncomplete() throws Exception {
        // Arrange
        ouvrir("ECL-2026-005");

        // Act
        ResultActions reponse = envoyer(conseillere, ECLOSIONS, ouverture("ECL-2026-005"));

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("eclosion.numero.deja-utilise"));
        envoyer(conseillere, ECLOSIONS, "{\"lieux\": [null]}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs", hasSize(4)));
    }

    @Test
    void doitAjusterLesLieuxEtLesMesures() throws Exception {
        // Arrange
        String eclosion = ouvrir("ECL-2026-006");

        // Act
        ResultActions reponse = envoyer(conseillere, ECLOSIONS + "/" + eclosion + "/perimetre", "{\"lieux\": [\"" + installation
                + "\"]}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, ECLOSIONS + "/" + eclosion).andExpect(jsonPath("$.mesures", hasSize(0)))
                .andExpect(jsonPath("$.eclosion.lieux[0]").value(installation));
    }

    @Test
    void doitPublierLesParametresEtValiderLesRegles() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, ECLOSIONS + "/parametres");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.categories[0].id").value(categorie))
                .andExpect(jsonPath("$.regles[0].programmeId").value(programme)).andExpect(jsonPath("$.agents", hasSize(0)))
                .andExpect(jsonPath("$.catalogues[0].code").isString());
        envoyer(administrateur, ECLOSIONS + "/parametres/signaux", "{\"regles\": [{\"seuil\": 1}, null]}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("regles"));
    }

    @Test
    void doitRefuserUnePermissionManquante() throws Exception {
        // Arrange
        String lecteur = Jetons.porteur(locataire, "eclosion.lire");

        // Act
        ResultActions reponse = envoyer(lecteur, ECLOSIONS, ouverture("ECL-2026-007"));

        // Assert
        reponse.andExpect(status().isForbidden());
        envoyer(lecteur, ECLOSIONS + "/" + UUID.randomUUID() + "/cloture", "{}").andExpect(status().isForbidden());
        envoyer(conseillere, ECLOSIONS + "/parametres/signaux", "{}").andExpect(status().isForbidden());
        lire(Jetons.porteur(locataire, "surveillance.lire"), ECLOSIONS).andExpect(status().isForbidden());
    }

    private String ouvrir(String numero) throws Exception {
        return idCree(envoyer(conseillere, ECLOSIONS, ouverture(numero)));
    }

    private String ouverture(String numero) {
        return "{\"numero\": \"" + numero + "\", \"categorieId\": \"" + categorie + "\", \"debut\": \"" + AUJOURDHUI.minusDays(5)
                + "\", \"lieux\": [\"" + installation + "\"], \"mesures\": [\"" + mesure + "\"]}";
    }

    private String cas(LocalDate debut) throws Exception {
        return idCree(envoyer(administrateur, "/api/v1/surveillance/cas", "{\"patientId\": \"" + patient + "\", \"programmeId\": \""
                + programme + "\", \"installationId\": \"" + installation + "\", \"debut\": \"" + debut + "\"}"));
    }

    private ResultActions rattacher(String eclosion, String cas, String justification) throws Exception {
        return envoyer(conseillere, ECLOSIONS + "/" + eclosion + "/cas", "{\"casId\": \"" + cas + "\", \"justification\": \""
                + justification + "\"}");
    }

    private ResultActions rattacherEnTantQue(String jeton, String eclosion, String cas) throws Exception {
        return envoyer(jeton, ECLOSIONS + "/" + eclosion + "/cas", "{\"casId\": \"" + cas + "\", \"justification\": \"Lien\"}");
    }

    private ResultActions cloturer(String eclosion, LocalDate fin) throws Exception {
        return envoyer(conseillere, ECLOSIONS + "/" + eclosion + "/cloture", "{\"fin\": \"" + fin + "\"}");
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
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
