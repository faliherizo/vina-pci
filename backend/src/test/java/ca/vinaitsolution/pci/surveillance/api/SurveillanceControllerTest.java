package ca.vinaitsolution.pci.surveillance.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.OruFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-03 de bout en bout sur PostgreSQL réel : un ORU reçu est évalué dans la même unité de travail que sa réception (CA-5), contre
 * des définitions rédigées et publiées par deux personnes (CA-1) ; simulation (CA-3), type inconnu (CA-4), portée (CA-6), CA-T.
 * Les moments HL7 sont relatifs à aujourd'hui : la simulation porte sur les 90 derniers jours de l'horloge réelle.
 */
class SurveillanceControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String DEFINITIONS = "/api/v1/surveillance/definitions";
    private static final DateTimeFormatter HL7 = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final LocalDateTime ADMISSION = LocalDateTime.now().withSecond(0).withNano(0).minusDays(6);
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "parcours.lire", "laboratoire.lire", "laboratoire.administrer", "surveillance.lire",
            "surveillance.administrer");
    private final String approbatrice = Jetons.porteur(locataire, "surveillance.lire", "surveillance.approuver");
    private final String moteur = Jetons.porteur(locataire, "integration.recevoir");
    private String installation;
    private String sarm;
    private String hemoculture;
    private String definition;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"SIL\", "
                + "\"systemeSource\": \"SIL-P\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        String specimens = catalogue("type-specimen");
        String organismes = catalogue("organisme");
        hemoculture = valeur(specimens, "HEMOC", "BC");
        sarm = valeur(organismes, "SARM", "MRSA");
        envoyer(administrateur, "/api/v1/laboratoire/parametres", "{\"catalogueSpecimensId\": \"" + specimens
                + "\", \"catalogueOrganismesId\": \"" + organismes + "\", \"codesObservationOrganisme\": [\"11475-1\"]}");
        String programmes = catalogue("programme");
        String programme = valeur(programmes, "SARM", "SARM-PROG");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        definition = idCree(envoyer(administrateur, DEFINITIONS, "{\"code\": \"sarm-nosocomial\", \"libelles\": {\"fr-CA\": "
                + "\"SARM nosocomial\"}, \"programmeId\": \"" + programme + "\"}"));
        rediger(administrateur, criteresSarm()).andExpect(status().isOk()).andExpect(jsonPath("$.numero").value(1));
        envoyer(approbatrice, DEFINITIONS + "/" + definition + "/publication", "{\"effetDu\": \"2020-01-01\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.numero").value(1)).andExpect(jsonPath("$.effetDu").value("2020-01-01"));
        recevoir(Hl7Fabrique.adt("A01", "ADT-1").texte(ADMISSION.format(HL7)));
    }

    @Test
    void doitCreerUnCasCandidatALaReceptionDUnSarmNosocomial() throws Exception {
        // Arrange
        recevoir(oru("ORU-1", "L-1", ADMISSION.plusHours(72))).andExpect(jsonPath("$.statut").value("TRAITE"));

        // Act
        ResultActions reponse = lire(administrateur, "/api/v1/surveillance/cas");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].detection.definitionId").value(definition))
                .andExpect(jsonPath("$.elements[0].detection.numeroVersion").value(1))
                .andExpect(jsonPath("$.elements[0].installationId").value(installation))
                .andExpect(jsonPath("$.elements[0].debut").value(ADMISSION.plusHours(72).toLocalDate().toString()))
                .andExpect(jsonPath("$.elements[0].etatId").doesNotExist())
                .andExpect(jsonPath("$.elements[0].version").value(0));
        assertThat(proprietaire().sql("SELECT est_satisfaite, criteres_satisfaits::text FROM surveillance.evaluation "
                + "WHERE locataire_id = :locataire").param("locataire", locataire)
                .query((ligne, rang) -> ligne.getBoolean(1) + " " + ligne.getString(2)).list())
                .containsExactly("true {ORGANISME,SPECIMEN,DELAI_ADMISSION}");
    }

    @Test
    void doitNeCreerAucunCasPourUnPrelevementAvant48h() throws Exception {
        // Arrange
        recevoir(oru("ORU-1", "L-1", ADMISSION.plusHours(24))).andExpect(jsonPath("$.statut").value("TRAITE"));

        // Act
        ResultActions reponse = lire(administrateur, "/api/v1/surveillance/cas");

        // Assert
        reponse.andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitListerLaDefinitionEtSesVersions() throws Exception {
        // Act
        ResultActions reponse = lire(administrateur, DEFINITIONS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("sarm-nosocomial"))
                .andExpect(jsonPath("$[0].versions[0].effetDu").value("2020-01-01"))
                .andExpect(jsonPath("$[0].versions[0].criteres", hasSize(3)))
                .andExpect(jsonPath("$[0].versions[0].criteres[2].heures").value(48))
                .andExpect(jsonPath("$[0].versions[0].approbateur").value(Jetons.sujet("surveillance.lire", "surveillance.approuver")));
    }

    @Test
    void doitRefuserQueLAuteurApprouveSonPropreBrouillon() throws Exception {
        // Arrange
        String polyvalent = Jetons.porteur(locataire, "surveillance.lire", "surveillance.administrer", "surveillance.approuver");
        rediger(polyvalent, criteresSarm());

        // Act
        ResultActions reponse = envoyer(polyvalent, DEFINITIONS + "/" + definition + "/publication", "{}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("surveillance.definition.auto-approbation"));
    }

    @Test
    void doitRefuserUnTypeDeCritereInconnu() throws Exception {
        // Act
        ResultActions reponse = rediger(administrateur, "[{\"type\": \"EXPRESSION\", \"valeurs\": []}]");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("criteres"))
                .andExpect(jsonPath("$.erreurs[0].code").value("surveillance.critere.type-inconnu"));
    }

    @Test
    void doitSimulerLaVersionSurLesResultatsRecusSansCreerDeCas() throws Exception {
        // Arrange
        recevoir(oru("ORU-1", "L-1", ADMISSION.plusHours(72)));
        recevoir(oru("ORU-2", "L-2", ADMISSION.plusHours(12)));

        // Act
        ResultActions reponse = lire(administrateur, DEFINITIONS + "/" + definition + "/versions/1/simulation?jours=30");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.resultatsEvalues").value(2))
                .andExpect(jsonPath("$.candidats").value(1)).andExpect(jsonPath("$.estTronquee").value(false));
        lire(administrateur, "/api/v1/surveillance/cas").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitLireLesValeursProposeesAuxCriteres() throws Exception {
        // Act
        ResultActions reponse = lire(administrateur, "/api/v1/surveillance/parametres");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.valeurs.organismes[0].id").value(sarm))
                .andExpect(jsonPath("$.valeurs.specimens[0].id").value(hemoculture))
                .andExpect(jsonPath("$.valeurs.programmes[0].code").value("SARM"))
                .andExpect(jsonPath("$.workflow.etatInitialId").doesNotExist()).andExpect(jsonPath("$.catalogues[0].code").isString());
    }

    @Test
    void doitLimiterLesCasALaPorteeEtAuTenant() throws Exception {
        // Arrange
        recevoir(oru("ORU-1", "L-1", ADMISSION.plusHours(72)));
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "surveillance.lire");

        // Act
        ResultActions reponse = lire(ailleurs, "/api/v1/surveillance/cas");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        lire(Jetons.porteurLimite(locataire, UUID.fromString(installation), "surveillance.lire"), "/api/v1/surveillance/cas")
                .andExpect(jsonPath("$.total").value(1));
        lire(Jetons.porteur(UUID.randomUUID(), "surveillance.lire"), "/api/v1/surveillance/cas")
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitReserverLaPublicationALaPermissionDApprobation() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, DEFINITIONS + "/" + definition + "/publication", "{}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUnProgrammeHorsDuCatalogueDesigne() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, DEFINITIONS, "{\"code\": \"sarm-nosocomial\", \"libelles\": {\"fr-CA\": "
                + "\"Doublon\"}, \"programmeId\": \"" + UUID.randomUUID() + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].code").value("surveillance.definition.programme-inconnu"));
    }

    private String criteresSarm() {
        return "[{\"type\": \"ORGANISME\", \"valeurs\": [\"" + sarm + "\"]}, {\"type\": \"SPECIMEN\", \"valeurs\": [\""
                + hemoculture + "\"]}, {\"type\": \"DELAI_ADMISSION\", \"heures\": 48}]";
    }

    private ResultActions rediger(String jeton, String criteres) throws Exception {
        return envoyer(jeton, DEFINITIONS + "/" + definition + "/versions", "{\"criteres\": " + criteres + "}");
    }

    /** Hémoculture à SARM du dossier H-123 pendant la visite V-1001, prélevée au moment donné. */
    private static String oru(String controle, String identifiant, LocalDateTime prelevement) {
        return OruFabrique.oru(controle).visite("V-1001").groupes(String.join("\r",
                OruFabrique.obr(identifiant, "F", "BC", prelevement.format(HL7)),
                "OBX|1|CWE|11475-1^Microorganisme^LN||MRSA^Organisme^L||||||F")).texte();
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
    }

    private String valeur(String catalogue, String code, String codeSource) throws Exception {
        String valeur = idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"SIL-P\", "
                + "\"codeSource\": \"" + codeSource + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return valeur;
    }

    private ResultActions recevoir(String contenu) throws Exception {
        return mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages").header(HttpHeaders.AUTHORIZATION, moteur)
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
