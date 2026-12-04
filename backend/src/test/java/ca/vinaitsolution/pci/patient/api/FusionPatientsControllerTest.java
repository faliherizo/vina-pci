package ca.vinaitsolution.pci.patient.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** ST-38 de bout en bout sur PostgreSQL réel : fusion appliquée par le port publié, consultation, recherche, rapprochement, défusion. */
class FusionPatientsControllerTest extends IntegrationPostgres {

    private static final String PATIENTS = "/api/v1/patients";
    private static final String MOTIF = "Fusion erronée signalée par les archives";

    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "patient.lire", "patient.creer", "patient.fusion.defaire");
    private final String lecteur = Jetons.porteur(locataire, "patient.lire");

    @Autowired
    private FusionsPatients fusions;

    @Autowired
    private RepertoirePatients repertoire;

    private String survivant;
    private String absorbe;

    @BeforeEach
    void fusionnerDeuxDossiers() throws Exception {
        String administrateur = Jetons.porteur(locataire, "referentiel.administrer");
        mvc.perform(post("/api/v1/referentiels/types-identifiant").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"code": "DOSSIER", "libelles": {"fr-CA": "Dossier"}, "portee": "LOCATAIRE", "algorithmeValidation": "AUCUNE",
                         "sensibilite": "MODEREE", "caracteresVisibles": 2, "estUnique": true, "exigeMotifDemasquage": false}"""))
                .andExpect(status().isCreated());
        survivant = creer("H-100");
        absorbe = creer("H-200");
        fusions.fusionner(new LocataireId(locataire), survivant, absorbe, "ADT A40 M1");
    }

    @Test
    void doitListerLaFusionDepuisLaFicheDuSurvivant() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENTS + "/" + survivant + "/fusions").header(HttpHeaders.AUTHORIZATION, lecteur));

        // Assert
        reponse.andExpect(status().isOk())
                .andExpect(jsonPath("$[0].survivantId").value(survivant))
                .andExpect(jsonPath("$[0].absorbeId").value(absorbe))
                .andExpect(jsonPath("$[0].origine").value("ADT A40 M1"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void doitRefuserLesFusionsDUnPatientInconnu() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENTS + "/" + UUID.randomUUID() + "/fusions").header(HttpHeaders.AUTHORIZATION, lecteur));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitMasquerLeDossierAbsorbeDeLaRechercheEcran() throws Exception {
        // Act
        ResultActions reponse = rechercher("H-200");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitGarderLaFicheDuDossierAbsorbeConsultable() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get(PATIENTS + "/" + absorbe).header(HttpHeaders.AUTHORIZATION, lecteur));

        // Assert
        reponse.andExpect(status().isOk());
    }

    @Test
    void doitRapprocherUnIdentifiantDuDossierAbsorbeVersLeSurvivant() {
        // Act
        List<String> rapproches = repertoire.rapprocher(new LocataireId(locataire), "DOSSIER", "H-200");

        // Assert
        assertThat(rapproches).containsExactly(survivant);
    }

    @Test
    void doitDefusionnerEtRendreLeDossierAbsorbeAuxRecherches() throws Exception {
        // Act
        ResultActions reponse = defusionner(survivant, fusionId(), "{\"motif\": \"" + MOTIF + "\"}", pilote);

        // Assert
        reponse.andExpect(status().isNoContent());
        rechercher("H-200").andExpect(jsonPath("$.elements[0].id").value(absorbe));
        mvc.perform(get(PATIENTS + "/" + absorbe + "/fusions").header(HttpHeaders.AUTHORIZATION, lecteur))
                .andExpect(jsonPath("$[0].active").value(false))
                .andExpect(jsonPath("$[0].defusion.motif").value(MOTIF));
    }

    @Test
    void doitRefuserUneSecondeDefusion() throws Exception {
        // Arrange
        String fusion = fusionId();
        defusionner(survivant, fusion, "{\"motif\": \"" + MOTIF + "\"}", pilote).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = defusionner(survivant, fusion, "{\"motif\": \"" + MOTIF + "\"}", pilote);

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("patient.fusion.deja-defaite"));
    }

    @Test
    void doitRefuserLaDefusionSansLaPermission() throws Exception {
        // Act
        ResultActions reponse = defusionner(survivant, fusionId(), "{\"motif\": \"" + MOTIF + "\"}", lecteur);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitExigerUnMotifDeDefusion() throws Exception {
        // Act
        ResultActions reponse = defusionner(survivant, fusionId(), "{\"motif\": \"bref\"}", pilote);

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("patient.fusion.motif-invalide"));
    }

    @Test
    void doitRefuserLaDefusionDUneFusionEtrangereAuPatient() throws Exception {
        // Arrange
        String tiers = creer("H-300");

        // Act
        ResultActions reponse = defusionner(tiers, fusionId(), "{\"motif\": \"" + MOTIF + "\"}", pilote);

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("patient.fusion.introuvable"));
    }

    @Test
    void doitIsolerLesFusionsDUnAutreTenant() throws Exception {
        // Arrange
        String etranger = Jetons.porteur(UUID.randomUUID(), "patient.lire");

        // Act
        ResultActions reponse = mvc.perform(get(PATIENTS + "/" + survivant + "/fusions").header(HttpHeaders.AUTHORIZATION, etranger));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    private String fusionId() throws Exception {
        String corps = mvc.perform(get(PATIENTS + "/" + survivant + "/fusions").header(HttpHeaders.AUTHORIZATION, lecteur))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corps, "$[0].id");
    }

    private ResultActions defusionner(String patient, String fusion, String corps, String jeton) throws Exception {
        return mvc.perform(post(PATIENTS + "/" + patient + "/fusions/" + fusion + "/defusion").header(HttpHeaders.AUTHORIZATION, jeton)
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions rechercher(String dossier) throws Exception {
        return mvc.perform(post(PATIENTS + "/recherches").header(HttpHeaders.AUTHORIZATION, lecteur).contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifiant\": {\"codeType\": \"DOSSIER\", \"valeur\": \"" + dossier + "\"}}"));
    }

    private String creer(String dossier) throws Exception {
        String corps = mvc.perform(post(PATIENTS).header(HttpHeaders.AUTHORIZATION, pilote).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\": \"Tremblay\", \"prenom\": \"Jeanne\", \"dateNaissance\": \"1985-04-12\", \"identifiants\": "
                                + "[{\"codeType\": \"DOSSIER\", \"valeur\": \"" + dossier + "\"}]}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(corps, "$.id");
    }
}
