package ca.vinaitsolution.pci.patient.api;

import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.doublure.PatientsFabrique;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-38 b de bout en bout sur PostgreSQL réel : la fiche du survivant réunit les données du dossier absorbé (précautions, portages,
 * décès) en indiquant leur dossier d'origine ; la fiche de l'absorbé n'en montre que les siennes ; la défusion défait la vue ; autre
 * tenant : 404.
 */
class VueConsolideeFusionTest extends IntegrationPostgres {

    private static final String PATIENTS = "/api/v1/patients/";

    private final UUID locataire = UUID.randomUUID();
    private final String lecteur = Jetons.porteur(locataire, "patient.lire", "precaution.lire", "alerte.lire", "mortalite.lire",
            "patient.fusion.defaire");

    @Autowired
    private PatientRepository patients;

    @Autowired
    private FusionsPatients fusions;

    @Autowired
    private PrecautionRepository precautions;

    @Autowired
    private PortageRepository portages;

    @Autowired
    private DecesRepository deces;

    private String survivant;
    private String absorbe;

    @BeforeEach
    void fusionnerDeuxDossiersPortantChacunSesDonnees() {
        LocataireId tenant = new LocataireId(locataire);
        survivant = patient(tenant);
        absorbe = patient(tenant);
        InstallationRef hull = new InstallationRef(UUID.randomUUID());
        precautions.ajouter(PrecautionFabrique.precaution(tenant, new PatientRef(UUID.fromString(survivant)), hull));
        precautions.ajouter(PrecautionFabrique.precaution(tenant, new PatientRef(UUID.fromString(absorbe)), hull));
        portages.ajouter(AlerteFabrique.portage(tenant, new ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef(UUID.fromString(absorbe))));
        deces.ajouter(MortaliteFabrique.deces(tenant, UUID.fromString(absorbe), UUID.randomUUID(), LocalDate.parse("2026-10-01")));
        fusions.fusionner(tenant, survivant, absorbe, "ADT A40 ST-38 b");
    }

    @Test
    void doitReunirSurLaFicheDuSurvivantLesDonneesDuDossierAbsorbe() throws Exception {
        // Act
        ResultActions reponse = lire(survivant, "precautions");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[*].patientId", containsInAnyOrder(survivant, absorbe)));
        lire(survivant, "portages").andExpect(jsonPath("$.elements[0].patientId").value(absorbe));
        lire(survivant, "deces").andExpect(jsonPath("$.deces.patientId").value(absorbe));
    }

    @Test
    void doitNeMontrerQueSesDonneesSurLaFicheDuDossierAbsorbe() throws Exception {
        // Act
        ResultActions reponse = lire(absorbe, "precautions");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].patientId").value(absorbe));
    }

    @Test
    void doitRetirerLesDonneesDuDossierDefusionne() throws Exception {
        // Arrange
        String corps = mvc.perform(get(PATIENTS + survivant + "/fusions").header(HttpHeaders.AUTHORIZATION, lecteur))
                .andReturn().getResponse().getContentAsString();
        String fusion = JsonPath.read(corps, "$[0].id");

        // Act
        ResultActions defusion = mvc.perform(post(PATIENTS + survivant + "/fusions/" + fusion + "/defusion")
                .header(HttpHeaders.AUTHORIZATION, lecteur).contentType(MediaType.APPLICATION_JSON)
                .content("{\"motif\": \"Fusion erronée signalée par les archives\"}"));

        // Assert
        defusion.andExpect(status().isNoContent());
        lire(survivant, "precautions").andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].patientId").value(survivant));
        lire(survivant, "portages").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRefuserLaVueConsolideeDUnAutreTenant() throws Exception {
        // Arrange
        String etranger = Jetons.porteur(UUID.randomUUID(), "patient.lire", "precaution.lire");

        // Act
        ResultActions reponse = mvc.perform(get(PATIENTS + survivant + "/precautions").header(HttpHeaders.AUTHORIZATION, etranger));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    private ResultActions lire(String patient, String section) throws Exception {
        return mvc.perform(get(PATIENTS + patient + "/" + section).header(HttpHeaders.AUTHORIZATION, lecteur));
    }

    private String patient(LocataireId tenant) {
        Patient patient = PatientsFabrique.patient(tenant);
        patients.ajouter(patient);
        return patient.id().valeur().toString();
    }
}
