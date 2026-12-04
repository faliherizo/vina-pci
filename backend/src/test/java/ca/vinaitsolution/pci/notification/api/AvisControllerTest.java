package ca.vinaitsolution.pci.notification.api;

import ca.vinaitsolution.pci.alerte.domaine.evenement.AlerteEmise;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.evenement.ComplicationSignalee;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-32 de bout en bout sur PostgreSQL réel : avis émis par les événements (alerte porteur, complication DACD), visibles selon les
 * permissions résolues côté serveur, lecture propre à chaque utilisateur, canal courriel du tenant, refus et isolation.
 */
class AvisControllerTest extends IntegrationPostgres {

    private static final String AVIS = "/api/v1/notifications/avis";
    private static final String PARAMETRES = "/api/v1/notifications/parametres";
    private static final String BOITE = "/api/v1/notifications";
    private final UUID locataire = UUID.randomUUID();
    private final String conseillere = Jetons.porteur(locataire, "alerte.lire");
    private final String collegue = Jetons.porteur(locataire, "alerte.lire", "patient.lire");
    private final String analyste = Jetons.porteur(locataire, "evenement.lire");
    private final String administrateur = Jetons.porteur(locataire, "notification.administrer");

    @Autowired
    private ApplicationEventPublisher evenements;

    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void emettreUneAlerteEtUneComplication() {
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new AlerteEmise(new LocataireId(locataire), UUID.randomUUID())));
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new ComplicationSignalee(new LocataireId(locataire),
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));
    }

    @Test
    void doitMontrerAChacunLesSeulsAvisDeSesPermissions() throws Exception {
        // Act
        ResultActions reponse = lire(conseillere, AVIS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].type").value("ALERTE_PORTEUR"))
                .andExpect(jsonPath("$.elements[0].chemin").value("/alertes"))
                .andExpect(jsonPath("$.elements[0].lu").value(false));
        lire(analyste, AVIS).andExpect(jsonPath("$.elements[0].type").value("COMPLICATION"));
    }

    @Test
    void doitBaisserLeCompteurDuSeulLecteur() throws Exception {
        // Arrange
        String id = JsonPath.read(lire(conseillere, AVIS).andReturn().getResponse().getContentAsString(), "$.elements[0].id");

        // Act
        ResultActions reponse = envoyer(conseillere, AVIS + "/" + id + "/lecture", "");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, AVIS + "/non-lus").andExpect(jsonPath("$.nombre").value(0));
        lire(collegue, AVIS + "/non-lus").andExpect(jsonPath("$.nombre").value(1));
    }

    @Test
    void doitToutMarquerCommeLu() throws Exception {
        // Act
        ResultActions reponse = envoyer(analyste, AVIS + "/lecture", "");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(analyste, AVIS + "/non-lus").andExpect(jsonPath("$.nombre").value(0));
        lire(analyste, AVIS).andExpect(jsonPath("$.elements[0].lu").value(true));
    }

    @Test
    void doitTaireUnAvisDUnTypeNonPermis() throws Exception {
        // Arrange
        String id = JsonPath.read(lire(analyste, AVIS).andReturn().getResponse().getContentAsString(), "$.elements[0].id");

        // Act
        ResultActions reponse = envoyer(conseillere, AVIS + "/" + id + "/lecture", "");

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("notification.avis.introuvable"));
    }

    @Test
    void doitIsolerLesAvisDUnAutreTenant() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteur(UUID.randomUUID(), "alerte.lire"), AVIS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitRefuserLesAvisALaConsoleDeLEditeur() throws Exception {
        // Act
        ResultActions reponse = lire(Jetons.porteurPlateforme("plateforme.locataires.lire"), AVIS + "/non-lus");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitDesactiverLeCanalCourrielSansToucherAuxAvis() throws Exception {
        // Arrange
        envoyer(administrateur, PARAMETRES, "{\"courrielActif\": false}").andExpect(status().isNoContent());

        // Act
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new AlerteEmise(new LocataireId(locataire), UUID.randomUUID())));

        // Assert
        lire(administrateur, PARAMETRES).andExpect(jsonPath("$.courrielActif").value(false));
        lire(administrateur, BOITE).andExpect(jsonPath("$.total").value(0));
        lire(conseillere, AVIS + "/non-lus").andExpect(jsonPath("$.nombre").value(2));
    }

    @Test
    void doitExigerLeChoixDuCanalCourriel() throws Exception {
        // Act
        ResultActions reponse = envoyer(administrateur, PARAMETRES, "{}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("courrielActif"));
    }

    @Test
    void doitReserverLesParametresALAdministrateur() throws Exception {
        // Act
        ResultActions reponse = envoyer(conseillere, PARAMETRES, "{\"courrielActif\": false}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }
}
