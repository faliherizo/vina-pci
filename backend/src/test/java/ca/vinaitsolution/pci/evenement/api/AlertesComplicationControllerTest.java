package ca.vinaitsolution.pci.evenement.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.port.UniteDeTravailEvenement;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-23 de bout en bout sur PostgreSQL réel : désignation journalisée, complication saisie et notification préparée (CA-1, CA-2), refus
 * (CA-3, CA-5), tenants isolés (CA-T), saisie et signalement atomiques (H-4).
 */
class AlertesComplicationControllerTest extends IntegrationPostgres {

    private static final String ALERTES = "/api/v1/evenements/alertes";
    private static final String FORMULAIRES = "/api/v1/configuration/formulaires";
    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "evenement.administrer", "configuration.administrer", "organisation.administrer",
            "notification.administrer", "audit.configuration.lire");
    private final String conseillere = Jetons.porteur(locataire, "evenement.lire", "evenement.saisir");
    private String installation;
    private String formulaire;
    private UUID patient;

    @Autowired
    private UniteDeTravailEvenement uniteDeTravail;

    @Autowired
    private EvenementRepository evenements;

    @BeforeEach
    void preparer() throws Exception {
        installation = idCree(envoyer(pilote, "/api/v1/installations",
                "{\"code\": \"HULL\", \"nom\": \"Hôpital de Hull\", \"activeDu\": \"2020-01-01\"}"));
        formulaire = idCree(envoyer(pilote, FORMULAIRES, "{\"code\": \"dacd\", \"libelles\": {\"fr-CA\": \"Complication DACD\"}, "
                + "\"champs\": [{\"code\": \"note\", \"libelles\": {\"fr-CA\": \"Note\"}, \"type\": \"TEXTE\"}]}"));
        envoyer(Jetons.porteur(locataire, "configuration.formulaire.publier"), FORMULAIRES + "/" + formulaire + "/publication", "{}")
                .andExpect(status().isNoContent());
        patient = UUID.randomUUID();
        proprietaire().sql("INSERT INTO patient.patient (locataire_id, id, nom, prenom, nom_normalise, date_naissance, "
                + "etat_identite) VALUES (?, ?, 'Côté', 'Ève', 'COTE', DATE '1940-01-01', 'PROVISOIRE')").params(locataire, patient).update();
        envoyer(pilote, "/api/v1/notifications/destinataires", "{\"destinataires\": {\"COMPLICATION\": [\"pci@exemple.ca\"]}}")
                .andExpect(status().isNoContent());
    }

    @Test
    void doitDesignerEtJournaliserLaDesignation() throws Exception {
        // Act
        ResultActions reponse = designer("[\"" + formulaire + "\", null]");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(pilote, ALERTES).andExpect(jsonPath("$.formulaires", hasSize(1))).andExpect(jsonPath("$.formulaires[0].code").value("dacd"))
                .andExpect(jsonPath("$.formulaires[0].designe").value(true));
        lire(pilote, "/api/v1/audit/configuration?famille=evenement.alertes").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitPreparerUneNotificationALaSaisieDUneComplication() throws Exception {
        // Arrange
        designer("[\"" + formulaire + "\"]").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = saisir();

        // Assert
        reponse.andExpect(status().isCreated());
        lire(pilote, "/api/v1/notifications").andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].type").value("COMPLICATION"))
                .andExpect(jsonPath("$.elements[0].destinataire").value("pci@exemple.ca"));
    }

    @Test
    void doitNeRienPreparerPourUnFormulaireNonDesigne() throws Exception {
        // Arrange
        designer("null").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = saisir();

        // Assert
        reponse.andExpect(status().isCreated());
        lire(pilote, "/api/v1/notifications").andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRefuserUnFormulaireInconnuSurSonChamp() throws Exception {
        // Act
        ResultActions reponse = designer("[\"" + UUID.randomUUID() + "\"]");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("formulaires"))
                .andExpect(jsonPath("$.erreurs[0].code").value("evenement.alertes.formulaire-inconnu"));
    }

    @Test
    void doitExigerLaPermissionEtIsolerLeTenant() throws Exception {
        // Arrange
        String intrus = Jetons.porteur(UUID.randomUUID(), "evenement.administrer");

        // Act
        ResultActions reponse = lire(conseillere, ALERTES);

        // Assert
        reponse.andExpect(status().isForbidden());
        envoyer(conseillere, ALERTES, "{}").andExpect(status().isForbidden());
        lire(intrus, ALERTES).andExpect(jsonPath("$.formulaires", hasSize(0)));
        envoyer(intrus, ALERTES, "{\"formulaires\": [\"" + formulaire + "\"]}").andExpect(status().isBadRequest());
    }

    @Test
    void doitAnnulerLaSaisieSiLeSignalementEchoue() throws Exception {
        // Arrange
        EvenementPatient evenement = new EvenementPatient(new EvenementId(UUID.randomUUID()), new LocataireId(locataire),
                new EvenementPatient.Contexte(new PatientRef(patient), new FormulaireRef(UUID.fromString(formulaire), 1),
                        new InstallationRef(UUID.fromString(installation)), LocalDateTime.parse("2026-03-11T09:00")), Map.of(),
                new Signature(new Acteur("conseillere-1"), Instant.parse("2026-03-11T13:00:00Z")));

        // Act
        Throwable echec = catchThrowable(() -> uniteDeTravail.executer(() -> {
            evenements.ajouter(evenement);
            throw new IllegalStateException("signalement impossible");
        }));

        // Assert
        assertThat(echec).isInstanceOf(IllegalStateException.class);
        lire(conseillere, "/api/v1/patients/" + patient + "/evenements").andExpect(jsonPath("$.total").value(0));
    }

    private ResultActions designer(String formulaires) throws Exception {
        return envoyer(pilote, ALERTES, "{\"formulaires\": " + formulaires + "}");
    }

    private ResultActions saisir() throws Exception {
        return envoyer(conseillere, "/api/v1/patients/" + patient + "/evenements", "{\"formulaireId\": \"" + formulaire + "\", "
                + "\"installationId\": \"" + installation + "\", \"moment\": \"2026-03-11T09:00:00\", \"valeurs\": {\"note\": \"x\"}}");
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
