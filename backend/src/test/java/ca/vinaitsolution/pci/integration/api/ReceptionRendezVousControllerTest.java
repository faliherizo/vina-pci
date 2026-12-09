package ca.vinaitsolution.pci.integration.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.RendezVousFabrique;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-51 de bout en bout sur PostgreSQL réel : un {@code SIU^S12} d'eRDV pour un usager sous précautions crée le rendez-vous, émet
 * l'avis {@code PORTEUR_ATTENDU} et l'ajoute aux porteurs attendus (CA-1, CA-5, CA-8) ; rejoué, il est sans effet et n'émet aucun
 * autre avis ; un patient inconnu met le message en exception (CA-2) ; la liste exige {@code parcours.lire}.
 */
class ReceptionRendezVousControllerTest extends IntegrationPostgres {

    private static final String RECEPTION = "/api/v1/integration/connecteurs/ERDV-HULL/messages";
    private static final String ATTENDUS = "/api/v1/parcours/rendez-vous-attendus";
    private static final DateTimeFormatter HL7 = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "integration.lire", "integration.administrer",
            "referentiel.lire", "referentiel.administrer", "organisation.lire", "organisation.administrer");
    private final String conseillere = Jetons.porteur(locataire, "parcours.lire");
    private final String moteur = Jetons.porteur(locataire, "integration.recevoir");
    private final String debut = JourPlateforme.aujourdhui().plusDays(10).format(HL7) + "0900";
    private String installation;

    @Autowired
    private RepertoirePatients patients;

    @Autowired
    private PrecautionRepository precautions;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        envoyer(administrateur, "/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, "
                + "\"portee\": \"INSTALLATION\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                + "\"caracteresVisibles\": 2, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
        installation = idCree(envoyer(administrateur, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        envoyer(administrateur, "/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}")
                .andExpect(status().isCreated());
        idCree(envoyer(administrateur, "/api/v1/integration/connecteurs", "{\"code\": \"ERDV-HULL\", \"nom\": \"eRDV\", "
                + "\"systemeSource\": \"ERDV\", \"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\"}"));
    }

    @Test
    void doitSignalerLUsagerSousPrecautionsAttenduEnClinique() throws Exception {
        // Arrange
        String patient = admettreSousPrecautions();

        // Act
        ResultActions reponse = recevoir(rendezVous("S12", "SIU-1"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("TRAITE"));
        lire(conseillere, ATTENDUS).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].patientId").value(patient))
                .andExpect(jsonPath("$.elements[0].installationId").value(installation))
                .andExpect(jsonPath("$.elements[0].clinique").value("CLIN-ORTHO"))
                .andExpect(jsonPath("$.elements[0].nom").doesNotExist());
        lire(conseillere, "/api/v1/notifications/avis").andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].type").value("PORTEUR_ATTENDU"))
                .andExpect(jsonPath("$.elements[0].chemin").value("/parcours/rendez-vous-attendus"));
    }

    @Test
    void doitLaisserSansEffetLeMemeRendezVousRecuDeNouveauSansAutreAvis() throws Exception {
        // Arrange
        admettreSousPrecautions();
        recevoir(rendezVous("S12", "SIU-1")).andExpect(status().isOk());

        // Act
        ResultActions reponse = recevoir(rendezVous("S14", "SIU-2"));

        // Assert
        reponse.andExpect(jsonPath("$.statut").value("SANS_EFFET"));
        lire(conseillere, "/api/v1/notifications/avis").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitMettreEnExceptionLeRendezVousDUnPatientInconnu() throws Exception {
        // Act
        ResultActions reponse = recevoir(rendezVous("S12", "SIU-1"));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EXCEPTION"))
                .andExpect(jsonPath("$.motif").value("integration.patient-inconnu"));
        lire(conseillere, ATTENDUS).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitReserverLaListeAuxLecteursDuParcours() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(locataire, "alerte.lire"), ATTENDUS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    /** Admission ADT du patient H-123, puis précaution additionnelle active depuis la veille. */
    private String admettreSousPrecautions() throws Exception {
        recevoir(Hl7Fabrique.adt("A01", "ADT-1").texte()).andExpect(jsonPath("$.statut").value("TRAITE"));
        LocataireId tenant = new LocataireId(locataire);
        String patient = patients.rapprocher(tenant, "DOSSIER", "H-123").getFirst();
        precautions.ajouter(PrecautionFabrique.precaution(tenant, new PatientRef(UUID.fromString(patient)),
                new InstallationRef(UUID.fromString(installation))));
        return patient;
    }

    private String rendezVous(String evenement, String controle) {
        return RendezVousFabrique.message(evenement, controle, RendezVousFabrique.sch("", "RDV-77^ERDV", debut),
                RendezVousFabrique.ail("CLIN-ORTHO", ""));
    }

    private ResultActions recevoir(String contenu) throws Exception {
        return mvc.perform(post(RECEPTION).header(HttpHeaders.AUTHORIZATION, moteur).contentType(MediaType.TEXT_PLAIN).content(contenu));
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
