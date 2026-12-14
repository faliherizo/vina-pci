package ca.vinaitsolution.pci.transmission.api;

import ca.vinaitsolution.pci.alerte.domaine.evenement.PortageSignale;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.surveillance.domaine.evenement.CasDecide;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-07 a de bout en bout sur PostgreSQL réel : désignation journalisée, décision désignée → transmission en attente dans sa transaction
 * (CA-1), autre programme ignoré (CA-4), destination non configurée → en attente sans tentative (CA-2 bis), refus et isolation (CA-T) ;
 * mode manuel SI-SPIN, file filtrée, limitée aux déclarations SI-SPIN sans le paramétrage, et saisie manuelle (ST-76).
 */
class TransmissionControllerTest extends IntegrationPostgres {

    private static final UUID ETAT = UUID.randomUUID();
    private static final UUID PROGRAMME = UUID.randomUUID();
    private static final UUID PATIENT = UUID.randomUUID();
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "transmission.administrer", "audit.configuration.lire");
    private final String conseillere = Jetons.porteur(locataire, "transmission.saisir");

    @Autowired
    private ApplicationEventPublisher evenements;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private DistribuerTransmissionsGestionnaire distribution;

    @Test
    void doitPreparerPuisGarderEnAttenteUneDecisionDesigneeSansCanalConfigure() throws Exception {
        // Arrange
        envoyer("{\"etatDeclencheur\": \"" + ETAT + "\", \"programmes\": [\"" + PROGRAMME + "\"]}").andExpect(status().isNoContent());
        decider(PROGRAMME);
        decider(UUID.randomUUID());

        // Act
        transaction.executeWithoutResult(etat -> distribution.traiter(new DistribuerTransmissionsCommande(new LocataireId(locataire))));

        // Assert
        lire("/api/v1/transmissions").andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.elements[0].tentatives").value(0)).andExpect(jsonPath("$.elements[0].motif").value("destination-non-configuree"))
                .andExpect(jsonPath("$.elements[0].destination").value("SI_SPIN")).andExpect(jsonPath("$.elements[0].nature").value("CAS"));
        lire("/api/v1/transmissions/designation").andExpect(jsonPath("$.etatDeclencheur").value(ETAT.toString()))
                .andExpect(jsonPath("$.programmes[0]").value(PROGRAMME.toString())).andExpect(jsonPath("$.portagesVersAdmission").value(false));
        lire("/api/v1/audit/configuration?famille=transmission.designation").andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void doitActiverLeRenvoiDesPortagesAuSystemeDAdmission() throws Exception {
        // Act
        ResultActions reponse = envoyer("{\"programmes\": [], \"portagesVersAdmission\": true}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire("/api/v1/transmissions/designation").andExpect(jsonPath("$.portagesVersAdmission").value(true))
                .andExpect(jsonPath("$.etatDeclencheur").isEmpty());
    }

    @Test
    void doitRefuserUneDesignationMalFormeeOuNonAutoriseeEtIsolerLesTenants() throws Exception {
        // Act
        ResultActions reponse = envoyer("{\"etatDeclencheur\": \"pas-un-identifiant\"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("etatDeclencheur"));
        mvc.perform(get("/api/v1/transmissions").header(HttpHeaders.AUTHORIZATION, Jetons.porteur(UUID.randomUUID(), "transmission.administrer")))
                .andExpect(jsonPath("$.total").value(0));
        mvc.perform(get("/api/v1/transmissions").header(HttpHeaders.AUTHORIZATION, Jetons.porteur(locataire, "patient.lire")))
                .andExpect(status().isForbidden());
        lire("/api/v1/transmissions/designation").andExpect(jsonPath("$.etatDeclencheur").doesNotExist());
    }

    @Test
    void doitFaireSaisirALaMainPuisMarquerSaisieUneDeclarationEnModeManuel() throws Exception {
        // Arrange
        String id = declarationASaisir();

        // Act
        ResultActions reponse = saisir(id, conseillere);

        // Assert
        reponse.andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/transmissions?statut=SAISIE_MANUELLE").header(HttpHeaders.AUTHORIZATION, conseillere))
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].id").value(id))
                .andExpect(jsonPath("$.elements[0].patient").value(PATIENT.toString()));
    }

    @Test
    void doitRefuserDeSaisirDeuxFoisLaMemeDeclaration() throws Exception {
        // Arrange
        String id = declarationASaisir();
        saisir(id, conseillere).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = saisir(id, conseillere);

        // Assert
        reponse.andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("transmission.saisie-impossible"));
    }

    @Test
    void doitRendreLeModeManuelDesigne() throws Exception {
        // Arrange
        envoyer("{\"programmes\": [], \"declarationsManuelles\": true}").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire("/api/v1/transmissions/designation");

        // Assert
        reponse.andExpect(jsonPath("$.declarationsManuelles").value(true));
    }

    @Test
    void doitRefuserLaSaisieSansLaPermissionDeSaisir() throws Exception {
        // Act
        ResultActions reponse = saisir(UUID.randomUUID().toString(), administrateur);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitTenirPourIntrouvableLaDeclarationDUnAutreTenant() throws Exception {
        // Arrange
        String id = declarationASaisir();

        // Act
        ResultActions reponse = saisir(id, Jetons.porteur(UUID.randomUUID(), "transmission.saisir"));

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitReserverLaDesignationAuParametrage() throws Exception {
        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/transmissions/designation").header(HttpHeaders.AUTHORIZATION, conseillere));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUnStatutInconnu() throws Exception {
        // Act
        ResultActions reponse = lire("/api/v1/transmissions?statut=INCONNU");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("statut"));
    }

    @Test
    void doitLimiterLaFileDeLaConseillereAuxDeclarationsSiSpin() throws Exception {
        // Arrange
        declarationEtRenvoiAuSystemeDAdmission();

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/transmissions").header(HttpHeaders.AUTHORIZATION, conseillere));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].destination").value("SI_SPIN"));
    }

    @Test
    void doitNeRienRendreALaConseillereQuiDemandeLesRenvoisAuSystemeDAdmission() throws Exception {
        // Arrange
        declarationEtRenvoiAuSystemeDAdmission();

        // Act
        ResultActions reponse = mvc.perform(get("/api/v1/transmissions?destination=ADMISSION").header(HttpHeaders.AUTHORIZATION, conseillere));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0)).andExpect(jsonPath("$.elements").isEmpty());
    }

    @Test
    void doitRendreToutesLesDestinationsAuParametrage() throws Exception {
        // Arrange
        declarationEtRenvoiAuSystemeDAdmission();

        // Act
        ResultActions reponse = lire("/api/v1/transmissions?destination=ADMISSION");

        // Assert
        reponse.andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.elements[0].destination").value("ADMISSION"));
        lire("/api/v1/transmissions").andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void doitRefuserUneDestinationInconnue() throws Exception {
        // Act
        ResultActions reponse = lire("/api/v1/transmissions?destination=INCONNUE");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("destination"))
                .andExpect(jsonPath("$.erreurs[0].code").value("transmission.destination-invalide"));
    }

    /** Une décision désignée (vers SI-SPIN) et un mouvement de portage renvoyé au système d'admission (ST-28). */
    private void declarationEtRenvoiAuSystemeDAdmission() throws Exception {
        envoyer("{\"etatDeclencheur\": \"" + ETAT + "\", \"programmes\": [\"" + PROGRAMME + "\"], \"portagesVersAdmission\": true}")
                .andExpect(status().isNoContent());
        decider(PROGRAMME);
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new PortageSignale(new LocataireId(locataire), UUID.randomUUID(), PATIENT,
                UUID.randomUUID(), PortageSignale.Mouvement.DEBUT, LocalDate.of(2026, 11, 10), Instant.parse("2026-11-12T21:00:00Z"))));
    }

    /** Déclencheur en mode manuel, décision désignée, distribution : une déclaration « à saisir », dont l'identifiant est rendu. */
    private String declarationASaisir() throws Exception {
        envoyer("{\"etatDeclencheur\": \"" + ETAT + "\", \"programmes\": [\"" + PROGRAMME + "\"], \"declarationsManuelles\": true}")
                .andExpect(status().isNoContent());
        decider(PROGRAMME);
        transaction.executeWithoutResult(etat -> distribution.traiter(new DistribuerTransmissionsCommande(new LocataireId(locataire))));
        return JsonPath.read(mvc.perform(get("/api/v1/transmissions?statut=A_SAISIR").header(HttpHeaders.AUTHORIZATION, conseillere))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.elements[0].id");
    }

    private ResultActions saisir(String id, String jeton) throws Exception {
        return mvc.perform(post("/api/v1/transmissions/" + id + "/saisie").header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private void decider(UUID programme) {
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new CasDecide(new LocataireId(locataire), UUID.randomUUID(), PATIENT,
                new CasDecide.Constat(programme, Optional.empty(), LocalDate.of(2026, 11, 1)), ETAT, Instant.parse("2026-11-12T20:00:00Z"))));
    }

    private ResultActions lire(String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, administrateur));
    }

    private ResultActions envoyer(String corps) throws Exception {
        return mvc.perform(post("/api/v1/transmissions/designation").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }
}
