package ca.vinaitsolution.pci.surveillance.api;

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

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-02 de bout en bout sur PostgreSQL réel : déclaration (CA-5), correction (CA-6), workflow configuré (CA-7), décision et
 * historique (CA-1, CA-8), transition interdite (CA-2), portée (CA-3), verrou optimiste (CA-4), autre tenant (CA-T), permissions.
 */
class CasControllerTest extends IntegrationPostgres {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String CAS = "/api/v1/surveillance/cas";
    private static final String WORKFLOW = "/api/v1/surveillance/parametres/workflow";
    private static final String ACQUISITION = "/api/v1/surveillance/parametres/acquisition";
    private static final String HIER = JourPlateforme.aujourdhui().minusDays(1).toString();
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer", "patient.lire",
            "patient.creer", "surveillance.lire", "surveillance.administrer");
    private final String conseillere = Jetons.porteur(locataire, "surveillance.lire", "surveillance.declarer",
            "surveillance.valider");
    private String installation;
    private String patient;
    private String programme;
    private String aValider;
    private String confirme;
    private String exclu;
    private String motif;
    private String etats;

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
        mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages")
                .header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "integration.recevoir"))
                .contentType(MediaType.TEXT_PLAIN).content(Hl7Fabrique.adt("A01", "ADT-1").texte("202601010800")));
        patient = proprietaire().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", locataire).query(String.class).single();
        String programmes = catalogue("programme");
        programme = valeur(programmes, "GASTRO");
        envoyer(administrateur, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        etats = catalogue("etat-cas");
        aValider = valeur(etats, "A-VALIDER");
        confirme = valeur(etats, "CONFIRME");
        exclu = valeur(etats, "EXCLU");
        String motifs = catalogue("motif-decision");
        motif = valeur(motifs, "CRITERES-REMPLIS");
        envoyer(administrateur, WORKFLOW + "/catalogues", "{\"catalogueEtatsId\": \"" + etats + "\", \"catalogueMotifsId\": \""
                + motifs + "\"}").andExpect(status().isNoContent());
    }

    @Test
    void doitDeclarerPuisConfirmerUnCasEnTracantLaDecision() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);

        // Act
        ResultActions reponse = decider(conseillere, cas, 0, confirme);

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, CAS + "/" + cas).andExpect(status().isOk())
                .andExpect(jsonPath("$.cas.etatId").value(confirme)).andExpect(jsonPath("$.cas.version").value(1))
                .andExpect(jsonPath("$.cas.declarePar").value(Jetons.sujet("surveillance.lire", "surveillance.declarer",
                        "surveillance.valider")))
                .andExpect(jsonPath("$.cas.detection").doesNotExist())
                .andExpect(jsonPath("$.decisions", hasSize(1))).andExpect(jsonPath("$.decisions[0].departId").value(aValider))
                .andExpect(jsonPath("$.decisions[0].arriveeId").value(confirme))
                .andExpect(jsonPath("$.decisions[0].motifId").value(motif))
                .andExpect(jsonPath("$.decisions[0].numeroVersion").doesNotExist());
    }

    @Test
    void doitListerLeCasDeclareDansLEtatInitialEtFiltrerParPatient() throws Exception {
        // Arrange
        String cas = declarer(conseillere);

        // Act
        ResultActions reponse = lire(conseillere, CAS + "?patientId=" + patient);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].id").value(cas)).andExpect(jsonPath("$.elements[0].programmeId").value(programme))
                .andExpect(jsonPath("$.elements[0].debut").value(HIER))
                .andExpect(jsonPath("$.elements[0].etatId").doesNotExist());
        lire(conseillere, CAS + "?patientId=" + UUID.randomUUID()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRefuserUneTransitionNonPrevue() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);

        // Act
        ResultActions reponse = decider(conseillere, cas, 0, exclu);

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("surveillance.cas.transition-interdite"));
    }

    @Test
    void doitRefuserLaSecondeDeDeuxDecisionsSurLaMemeVersion() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);
        decider(conseillere, cas, 0, confirme).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = decider(conseillere, cas, 0, confirme);

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("surveillance.cas.version-perimee"));
    }

    @Test
    void doitCacherUnCasHorsDeLaPorteeEtDuTenant() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);
        String ailleurs = Jetons.porteurLimite(locataire, UUID.randomUUID(), "surveillance.lire", "surveillance.valider");
        String autreTenant = Jetons.porteur(UUID.randomUUID(), "surveillance.lire", "surveillance.valider");

        // Act
        ResultActions reponse = lire(ailleurs, CAS + "/" + cas);

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("surveillance.cas.introuvable"));
        decider(ailleurs, cas, 0, confirme).andExpect(status().isNotFound());
        lire(autreTenant, CAS + "/" + cas).andExpect(status().isNotFound());
        decider(autreTenant, cas, 0, confirme).andExpect(status().isNotFound());
        lire(Jetons.porteurLimite(locataire, UUID.fromString(installation), "surveillance.lire"), CAS + "/" + cas)
                .andExpect(status().isOk());
    }

    @Test
    void doitCorrigerUnCasDeclareAvantDecisionSeulement() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);
        corriger(cas, 0).andExpect(status().isNoContent());
        decider(conseillere, cas, 1, confirme).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = corriger(cas, 2);

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("surveillance.cas.non-modifiable"));
    }

    @Test
    void doitRefuserUneDecisionSansReglesDeWorkflow() throws Exception {
        // Arrange
        String cas = declarer(conseillere);

        // Act
        ResultActions reponse = decider(conseillere, cas, 0, confirme);

        // Assert
        reponse.andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("surveillance.cas.workflow-absent"));
    }

    @Test
    void doitRefuserUnEtatHorsDuCatalogueDesEtats() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, WORKFLOW + "/regles", "{\"etatInitialId\": \"" + aValider
                + "\", \"transitions\": [{\"departId\": \"" + aValider + "\", \"arriveeId\": \"" + UUID.randomUUID() + "\"}]}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("transitions"));
    }

    @Test
    void doitPublierLeWorkflowEtSesValeursDansLesParametres() throws Exception {
        // Arrange
        configurerLesRegles();

        // Act
        ResultActions reponse = lire(administrateur, "/api/v1/surveillance/parametres");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.workflow.catalogueEtatsId").value(etats))
                .andExpect(jsonPath("$.workflow.etatInitialId").value(aValider))
                .andExpect(jsonPath("$.workflow.transitions", hasSize(2)))
                .andExpect(jsonPath("$.valeurs.etats", hasSize(3))).andExpect(jsonPath("$.valeurs.motifs[0].id").value(motif));
    }

    @Test
    void doitRefuserUnePermissionManquante() throws Exception {
        // Arrange
        String lecteur = Jetons.porteur(locataire, "surveillance.lire");

        // Act
        ResultActions reponse = envoyer(lecteur, CAS, saisie(patient));

        // Assert
        reponse.andExpect(status().isForbidden());
        decider(lecteur, UUID.randomUUID().toString(), 0, confirme).andExpect(status().isForbidden());
        envoyer(conseillere, WORKFLOW + "/catalogues", "{}").andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUneDeclarationIncompleteSurChaqueChamp() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, CAS, "{\"patientId\": \"" + patient + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs", hasSize(3)));
        envoyer(conseillere, CAS, "{}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs[0].champ").value("patientId"));
        envoyer(conseillere, CAS, saisie(UUID.randomUUID().toString())).andExpect(status().isNotFound());
    }

    @Test
    void doitExigerLaVersionLueAvantDeDecider() throws Exception {
        // Arrange
        configurerLesRegles();
        String cas = declarer(conseillere);

        // Act
        ResultActions reponse = envoyer(conseillere, CAS + "/" + cas + "/decisions", "{\"etatId\": \"" + confirme + "\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("version"))
                .andExpect(jsonPath("$.erreurs[0].code").value("surveillance.cas.version-requise"));
    }

    /** ST-17, CA-4 : seuil de 48 h fixé, séjour en cours depuis janvier → le cas déclaré hier est nosocomial et filtrable. */
    @Test
    void doitQualifierLAcquisitionSelonLeSeuilDuTenant() throws Exception {
        // Arrange
        envoyer(administrateur, ACQUISITION, "{\"seuilHeures\": 48}").andExpect(status().isNoContent());

        // Act
        String cas = declarer(conseillere);

        // Assert
        lire(conseillere, CAS + "?acquisition=NOSOCOMIALE").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].id").value(cas)).andExpect(jsonPath("$.elements[0].acquisition").value("NOSOCOMIALE"));
        lire(conseillere, CAS + "?acquisition=COMMUNAUTAIRE").andExpect(jsonPath("$.total").value(0));
        lire(conseillere, ACQUISITION).andExpect(status().isOk()).andExpect(jsonPath("$.seuilHeures").value(48));
    }

    @Test
    void doitLaisserLAcquisitionIndetermineeSansSeuil() throws Exception {
        // Act
        String cas = declarer(conseillere);

        // Assert
        lire(conseillere, CAS + "/" + cas).andExpect(jsonPath("$.cas.acquisition").value("INDETERMINEE"));
        lire(conseillere, ACQUISITION).andExpect(jsonPath("$.seuilHeures").doesNotExist());
    }

    @Test
    void doitRefuserUnSeuilHorsBornes() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, ACQUISITION, "{\"seuilHeures\": 0}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("seuilNosocomialHeures"));
    }

    @Test
    void doitRefuserUneAcquisitionInconnue() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, CAS + "?acquisition=AUTRE");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("acquisition"));
    }

    @Test
    void doitReserverLeSeuilALAdministration() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, ACQUISITION, "{\"seuilHeures\": 48}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private void configurerLesRegles() throws Exception {
        envoyer(administrateur, WORKFLOW + "/regles", "{\"etatInitialId\": \"" + aValider + "\", \"transitions\": [{\"departId\": \""
                + aValider + "\", \"arriveeId\": \"" + confirme + "\"}, {\"departId\": \"" + confirme + "\", \"arriveeId\": \""
                + aValider + "\"}]}").andExpect(status().isNoContent());
    }

    private String saisie(String patientDeclare) {
        return "{\"patientId\": \"" + patientDeclare + "\", \"programmeId\": \"" + programme + "\", \"installationId\": \""
                + installation + "\", \"debut\": \"" + HIER + "\"}";
    }

    private String declarer(String jeton) throws Exception {
        return idCree(envoyer(jeton, CAS, saisie(patient)));
    }

    private ResultActions corriger(String cas, int version) throws Exception {
        return mvc.perform(post(CAS + "/" + cas + "/correction").header(HttpHeaders.AUTHORIZATION, conseillere)
                .contentType(MediaType.APPLICATION_JSON).content("{\"version\": " + version + ", \"programmeId\": \"" + programme
                        + "\", \"installationId\": \"" + installation + "\", \"debut\": \"" + HIER + "\"}"));
    }

    private ResultActions decider(String jeton, String cas, int version, String etat) throws Exception {
        return envoyer(jeton, CAS + "/" + cas + "/decisions", "{\"version\": " + version + ", \"etatId\": \"" + etat
                + "\", \"motifId\": \"" + motif + "\"}");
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
