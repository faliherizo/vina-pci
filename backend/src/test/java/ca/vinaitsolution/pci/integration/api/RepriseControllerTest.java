package ca.vinaitsolution.pci.integration.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-47 de bout en bout sur PostgreSQL : gabarit (CA-1), reprise des portages au gabarit puis alerte au transfert (CA-2, CA-4), fichier
 * décrit (CA-3), rapport des lignes rejetées sans valeur du fichier (CA-5), relance sans doublon (CA-6), isolation et permission (CA-8) ;
 * un comportement par test.
 */
class RepriseControllerTest extends IntegrationPostgres {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String REPRISES = "/api/v1/integration/reprises";
    private static final String ENTETE = "identifiant,agent,debut,fin,motif_fin\r\n";
    /** Dates relatives au jour : la profondeur de deux ans est jugée sur l'horloge réelle de l'application (revue ST-49, M-1). */
    private static final LocalDate LEVEE = JourPlateforme.aujourdhui().minusMonths(3);
    private static final String FICHIER_FAUTIF = ENTETE
            + "H-999-SECRET,SARM,2025-03-14,,\r\nH-123,INCONNU,2025-03-14,,\r\nH-123,SARM,,,\r\nH-123,SARM,2025-03-14,,\r\n";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer", "integration.migrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "alerte.administrer", "alerte.lire");
    private String patient;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}").andExpect(status().isCreated());
        String installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"URG\"}"));
        idCree(envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"MED\", \"nom\": \"MED\"}"));
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"ADT\", "
                + "\"systemeSource\": \"CLINIBASE\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
        recevoir(Hl7Fabrique.adt("A01", "ADT-1").texte()).andExpect(jsonPath("$.statut").value("TRAITE"));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String agents = catalogue("agent-bmr");
        valeur(agents, "SARM", "SARM");
        String motifs = catalogue("motif-fin-portage");
        valeur(motifs, "NEGATIVATION", "NEG");
        envoyer(administrateur, "/api/v1/alertes/parametres", "{\"catalogueAgentsId\": \"" + agents + "\", \"catalogueMotifsFinId\": \""
                + motifs + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitPublierLeGabaritDesPortages() throws Exception {
        // Act
        ResultActions reponse = lire(administrateur, REPRISES + "/gabarit");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("gabarit-reprise-portages.csv")))
                .andExpect(content().string(startsWith(ENTETE)));
    }

    @Test
    void doitReprendreLesPortagesDuGabarit() throws Exception {
        // Act
        ResultActions reponse = reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,\r\nH-123,SARM,2024-01-01," + LEVEE + ",NEG\r\n",
                "typeIdentifiant", "DOSSIER", "systemeSource", "SPI"));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.nature").value("PORTAGE")).andExpect(jsonPath("$.lues").value(2))
                .andExpect(jsonPath("$.reprises").value(2)).andExpect(jsonPath("$.rejetees").value(0));
        lire(administrateur, "/api/v1/patients/" + patient + "/portages").andExpect(jsonPath("$.total").value(2));
    }

    /** CA-4 : un portage actif repris déclenche l'alerte au transfert suivant (ST-28). */
    @Test
    void doitAlerterAuTransfertDUnPorteurRepris() throws Exception {
        // Arrange
        reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,\r\n", "typeIdentifiant", "DOSSIER", "systemeSource", "SPI"));

        // Act
        ResultActions transfert = recevoir(Hl7Fabrique.adt("A02", "ADT-2").unite("MED").texte("202611031000"));

        // Assert
        transfert.andExpect(jsonPath("$.statut").value("TRAITE"));
        lire(administrateur, "/api/v1/alertes").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitCompterLesLignesRejeteesEtLeurTaux() throws Exception {
        // Act
        ResultActions reponse = reprendre(Map.of("contenu", FICHIER_FAUTIF, "typeIdentifiant", "DOSSIER", "systemeSource", "SPI"));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.rejetees").value(3)).andExpect(jsonPath("$.tauxRejet").value(75.0));
    }

    @Test
    void doitRapporterLesLignesRejeteesSansValeurDuFichier() throws Exception {
        // Arrange
        String rapport = reprendre(Map.of("contenu", FICHIER_FAUTIF, "typeIdentifiant", "DOSSIER", "systemeSource", "SPI"))
                .andReturn().getResponse().getContentAsString();

        // Act
        ResultActions rejets = lire(administrateur, REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets?page=1&taille=2");

        // Assert
        rejets.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3)).andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.elements[0].ligne").value(2))
                .andExpect(jsonPath("$.elements[0].code").value("integration.reprise.patient-introuvable"))
                .andExpect(jsonPath("$.elements[1].code").value("alerte.reprise.agent-sans-correspondance"))
                .andExpect(content().string(not(containsString("H-999"))));
    }

    @Test
    void doitCompterLesDoublonsALaRelance() throws Exception {
        // Arrange
        Map<String, Object> demande = Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,\r\n", "typeIdentifiant", "DOSSIER",
                "systemeSource", "SPI");
        reprendre(demande);

        // Act
        ResultActions relance = reprendre(demande);

        // Assert
        relance.andExpect(jsonPath("$.doublons").value(1)).andExpect(jsonPath("$.reprises").value(0));
        lire(administrateur, REPRISES).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].doublons").value(1));
        lire(administrateur, "/api/v1/patients/" + patient + "/portages").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitReprendreUnFichierDecritParLePilote() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("IDENTIFIANT", "dossier", "AGENT", "germe",
                "DEBUT", "depuis"), "formatDate", "dd/MM/yyyy");

        // Act
        ResultActions reponse = reprendre(Map.of("contenu", "germe;dossier;depuis\nSARM;H-123;14/03/2025\n", "typeIdentifiant", "DOSSIER",
                "systemeSource", "SPI", "description", description));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.reprises").value(1));
    }

    @Test
    void doitRefuserUnTypeDIdentifiantInconnu() throws Exception {
        // Act
        ResultActions inconnu = reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,", "typeIdentifiant", "NAS",
                "systemeSource", "SPI"));

        // Assert
        inconnu.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("typeIdentifiant"))
                .andExpect(jsonPath("$.erreurs[0].code").value("integration.reprise.type-identifiant-inconnu"));
    }

    /** ST-52, CA-3 : une date « depuis » future est refusée sur son champ. */
    @Test
    void doitRefuserUneProfondeurFuture() throws Exception {
        // Act
        ResultActions future = reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,", "typeIdentifiant", "DOSSIER",
                "systemeSource", "SPI", "depuis", JourPlateforme.aujourdhui().plusDays(2).toString()));

        // Assert
        future.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("depuis"))
                .andExpect(jsonPath("$.erreurs[0].code").value("integration.reprise.depuis-future"));
    }

    /** ST-52, CA-4 et CA-6 : un agent non retenu est hors portée ; la portée figure au rapport et à la liste. */
    @Test
    void doitRendreLaPorteeAuRapport() throws Exception {
        // Act
        ResultActions reponse = reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2012-03-14,,\r\nH-123,ERV,2012-03-14,,\r\n",
                "typeIdentifiant", "DOSSIER", "systemeSource", "SPI", "depuis", "2011-01-01", "agents", List.of("sarm")));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.depuis").value("2011-01-01"))
                .andExpect(jsonPath("$.agents[0]").value("SARM")).andExpect(jsonPath("$.reprises").value(1))
                .andExpect(jsonPath("$.horsProfondeur").value(1));
        lire(administrateur, REPRISES).andExpect(jsonPath("$.elements[0].depuis").value("2011-01-01"));
    }

    /** ST-53, CA-2 et CA-7 : l'usager absent (NAM de portée tenant) est créé, son portage repris ; le rapport ne cite aucune identité. */
    @Test
    void doitCreerLePatientAbsentPuisReprendreSonPortage() throws Exception {
        // Arrange
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}").andExpect(status().isCreated());

        // Act
        ResultActions reponse = reprendre(avecIdentite("NAM", "FICT50050299;SARM;" + LEVEE + ";Fictif-Absent;Lise;1950-05-02\n"));

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(jsonPath("$.reprises").value(1)).andExpect(jsonPath("$.rejetees").value(0));
        reponse.andExpect(content().string(not(containsString("Fictif-Absent")))).andExpect(content().string(not(containsString("FICT5005"))));
        assertThat(proprietaire().sql("SELECT count(*) FROM patient.patient WHERE locataire_id = :locataire").param("locataire", locataire)
                .query(Long.class).single()).isEqualTo(2L);
    }

    /** ST-53, CA-6 : un type d'identifiant propre à une installation ne permet pas l'inscription : ligne rejetée avec le code du refus. */
    @Test
    void doitRejeterLaCreationRefuseeParLeModulePatient() throws Exception {
        // Act
        String rapport = reprendre(avecIdentite("DOSSIER", "H-ABSENT;SARM;" + LEVEE + ";Fictif-Absent;Lise;1950-05-02\n"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.rejetees").value(1)).andReturn().getResponse().getContentAsString();

        // Assert
        lire(administrateur, REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets")
                .andExpect(jsonPath("$.elements[0].code").value("patient.identifiant.installation-requise"));
    }

    /** ST-54, CA-3 : les notes et le prélèvement d'origine accompagnent le portage repris, lu au dossier du patient. */
    @Test
    void doitMontrerLOrigineDUnPortageRepris() throws Exception {
        // Arrange
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("IDENTIFIANT", "id", "AGENT", "agent",
                "DEBUT", "debut", "NOTES", "notes", "PRELEVEMENT", "preleve", "RESULTAT", "resultat"), "formatDate", "yyyy-MM-dd");
        reprendre(Map.of("contenu", "id;agent;debut;notes;preleve;resultat\nH-123;SARM;" + LEVEE + ";Porteur connu;2025-03-10;POSITIF\n",
                "typeIdentifiant", "DOSSIER", "systemeSource", "SPI", "description", description)).andExpect(jsonPath("$.reprises").value(1));

        // Act
        ResultActions portages = lire(administrateur, "/api/v1/patients/" + patient + "/portages");

        // Assert
        portages.andExpect(jsonPath("$.elements[0].origine.notes").value("Porteur connu"))
                .andExpect(jsonPath("$.elements[0].origine.prelevementLe").value("2025-03-10"))
                .andExpect(jsonPath("$.elements[0].origine.resultat").value("POSITIF"));
    }

    private static Map<String, Object> avecIdentite(String type, String lignes) {
        Map<String, Object> description = Map.of("separateur", ";", "colonnes", Map.of("IDENTIFIANT", "id", "AGENT", "agent",
                "DEBUT", "debut", "NOM", "nom", "PRENOM", "prenom", "NAISSANCE", "naissance"), "formatDate", "yyyy-MM-dd");
        return Map.of("contenu", "id;agent;debut;nom;prenom;naissance\n" + lignes, "typeIdentifiant", type, "systemeSource", "SPI",
                "description", description);
    }

    @Test
    void doitRefuserUnFichierVide() throws Exception {
        // Act
        ResultActions vide = reprendre(Map.of("typeIdentifiant", "DOSSIER", "systemeSource", "SPI"));

        // Assert
        vide.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("integration.reprise.vide"));
    }

    @Test
    void doitNeListerAucuneRepriseDUnAutreTenant() throws Exception {
        // Arrange
        reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,\r\n", "typeIdentifiant", "DOSSIER", "systemeSource", "SPI"));

        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "integration.migrer"), REPRISES);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitTaireLesRejetsDUneRepriseDUnAutreTenant() throws Exception {
        // Arrange
        String rapport = reprendre(Map.of("contenu", ENTETE + "H-123,SARM,2025-03-14,,\r\n", "typeIdentifiant", "DOSSIER",
                "systemeSource", "SPI")).andReturn().getResponse().getContentAsString();

        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "integration.migrer"),
                REPRISES + "/" + JsonPath.read(rapport, "$.id") + "/rejets");

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("integration.reprise.introuvable"));
    }

    /** CA-8 : chaque route de la reprise exige {@code integration.migrer}. */
    @ParameterizedTest
    @CsvSource({"GET, /api/v1/integration/reprises", "GET, /api/v1/integration/reprises/gabarit",
        "POST, /api/v1/integration/reprises/portages"})
    void doitExigerLaPermissionDeMigrer(String methode, String chemin) throws Exception {
        // Act
        ResultActions reponse = mvc.perform(request(HttpMethod.valueOf(methode), chemin)
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.lire"))
                .contentType(MediaType.APPLICATION_JSON).content("{}"));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private ResultActions reprendre(Map<String, Object> demande) throws Exception {
        return mvc.perform(post(REPRISES + "/portages").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(demande)));
    }

    private String catalogue(String code) throws Exception {
        return idCree(envoyer(administrateur, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
    }

    /** Valeur du catalogue et sa correspondance depuis le système source SPI. */
    private void valeur(String catalogue, String code, String codeSource) throws Exception {
        String valeur = idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code
                + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(administrateur, CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"SPI\", \"codeSource\": \""
                + codeSource + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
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
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
