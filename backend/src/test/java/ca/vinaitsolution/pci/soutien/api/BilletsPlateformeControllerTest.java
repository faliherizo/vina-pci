package ca.vinaitsolution.pci.soutien.api;

import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-68 côté éditeur, de bout en bout sur PostgreSQL réel : file de tous les tenants (CA-4), réponse, reclassement, résolution
 * (CA-5), consultation de la capture consignée et visible du demandeur (ADR 0060) ; permissions {@code plateforme.soutien.*}.
 */
class BilletsPlateformeControllerTest extends IntegrationPostgres {

    private static final String FILE = "/api/v1/plateforme/billets";
    private final UUID locataire = UUID.randomUUID();
    private final String demandeuse = Jetons.porteur(locataire, "surveillance.lire");
    private final String soutien = Jetons.porteurPlateforme("plateforme.soutien.lire", "plateforme.soutien.traiter");
    private final String lecteur = Jetons.porteurPlateforme("plateforme.soutien.lire");
    private String billet;

    @BeforeEach
    void signalerUnBillet() throws Exception {
        billet = JsonPath.read(envoyer(demandeuse, BilletControllerTest.BILLETS, BilletControllerTest.corps("P2", SoutienFabrique.PNG,
                true)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }

    @Test
    void doitPresenterLeBilletDansLaFileAvecLeCodeDeSonTenant() throws Exception {
        // Act
        ResultActions reponse = lire(soutien, FILE + "?priorite=P2&statut=NOUVEAU&ouverts=true&taille=100");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.elements[*].priorite").value(everyItem(is("P2"))))
                .andExpect(jsonPath("$.elements[*].locataireCode").value(everyItem(notNullValue())));
        lire(soutien, FILE + "/" + billet).andExpect(status().isOk()).andExpect(jsonPath("$.titre").value("La liste des cas est vide"))
                .andExpect(jsonPath("$.locataireCode").value("t-" + locataire.toString().replace("-", "")))
                .andExpect(jsonPath("$.demandeur").isNotEmpty());
        lire(soutien, FILE + "/synthese").andExpect(status().isOk()).andExpect(jsonPath("$.ouvertsParPriorite.P2").isNumber());
    }

    @Test
    void doitRefuserUnFiltreInconnu() throws Exception {
        // Act
        ResultActions reponse = lire(soutien, FILE + "?priorite=P7");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].code").value("soutien.priorite-invalide"));
    }

    @Test
    void doitRepondreReclasserPuisResoudreLeBillet() throws Exception {
        // Arrange
        envoyer(soutien, FILE + "/" + billet + "/messages", "{\"texte\": \"Pouvez-vous préciser l'unité ?\", \"attendreDemandeur\": true}")
                .andExpect(status().isNoContent());
        envoyer(soutien, FILE + "/" + billet + "/priorite", "{\"priorite\": \"P1\"}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = envoyer(soutien, FILE + "/" + billet + "/statut", "{\"statut\": \"RESOLU\"}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(demandeuse, BilletControllerTest.BILLETS + "/" + billet).andExpect(jsonPath("$.statut").value("RESOLU"))
                .andExpect(jsonPath("$.priorite").value("P1")).andExpect(jsonPath("$.messages[0].auteur").value("EDITEUR"))
                .andExpect(jsonPath("$.prisEnChargeLe").isNotEmpty()).andExpect(jsonPath("$.resoluLe").isNotEmpty());
    }

    @Test
    void doitEcarterLesBilletsFermesDesBilletsOuverts() throws Exception {
        // Arrange
        envoyer(soutien, FILE + "/" + billet + "/statut", "{\"statut\": \"FERME\"}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(soutien, FILE + "?statut=FERME&ouverts=true&taille=100");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.elements", hasSize(0)));
        lire(soutien, FILE + "?statut=FERME&ouverts=false&taille=100").andExpect(jsonPath("$.elements[*].statut").value(everyItem(is("FERME"))))
                .andExpect(jsonPath("$.total").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void doitRefuserDeFermerDeuxFois() throws Exception {
        // Arrange
        envoyer(soutien, FILE + "/" + billet + "/statut", "{\"statut\": \"FERME\"}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = envoyer(soutien, FILE + "/" + billet + "/statut", "{\"statut\": \"FERME\"}");

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("soutien.transition-invalide"));
    }

    @Test
    void doitConsignerChaqueConsultationDeLaCaptureEtLaMontrerAuDemandeur() throws Exception {
        // Act
        ResultActions reponse = lire(lecteur, FILE + "/" + billet + "/capture");

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().bytes(SoutienFabrique.PNG));
        lire(demandeuse, BilletControllerTest.BILLETS + "/" + billet).andExpect(jsonPath("$.consultationsCapture", hasSize(1)));
    }

    @Test
    void doitReserverLeTraitementALaPermissionTraiter() throws Exception {
        // Act
        ResultActions reponse = envoyer(lecteur, FILE + "/" + billet + "/statut", "{\"statut\": \"RESOLU\"}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitTenirPourIntrouvableUnBilletInconnu() throws Exception {
        // Act
        ResultActions reponse = lire(soutien, FILE + "/" + UUID.randomUUID());

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }
}
