package ca.vinaitsolution.pci.mortalite.api;

import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-34 de bout en bout sur PostgreSQL réel : décès reçu de l'ADT (PID-29, PID-30), disposition PV1-36 traduite par la correspondance
 * du tenant, priorité sur la saisie, complément (CA-1 à CA-4), permissions et autre tenant (R-10).
 */
class DecesAdtControllerTest extends IntegrationPostgres {

    private static final String DOSSIER = "H-123^^^HULL^MR~TREJ85041299^^^RAMQ^JHN";
    private final UUID locataire = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(locataire, "referentiel.administrer", "organisation.lire", "organisation.administrer",
            "integration.administrer", "integration.lire", "parcours.lire");
    private final String moteur = Jetons.porteur(locataire, "integration.recevoir");
    private final String conseillere = Jetons.porteur(locataire, "mortalite.lire", "mortalite.declarer");
    private String installation;
    private String patient;

    @BeforeEach
    void configurerLeTenant() throws Exception {
        creer("/api/v1/referentiels/types-identifiant", "{\"code\": \"DOSSIER\", \"libelles\": {\"fr-CA\": \"Dossier\"}, \"portee\": \"INSTALLATION\", "
                + "\"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", \"caracteresVisibles\": 2, \"estUnique\": true, "
                + "\"exigeMotifDemasquage\": false}");
        creer("/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, \"portee\": \"LOCATAIRE\", "
                + "\"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", \"caracteresVisibles\": 4, \"estUnique\": false, "
                + "\"exigeMotifDemasquage\": false}");
        installation = JsonPath.read(creer("/api/v1/installations", "{\"code\": \"HULL\", \"nom\": \"Hull\", \"activeDu\": \"2020-01-01\"}")
                .andReturn().getResponse().getContentAsString(), "$.id");
        creer("/api/v1/installations/" + installation + "/unites", "{\"code\": \"URG\", \"nom\": \"Urgence\"}");
        creer("/api/v1/integration/connecteurs", "{\"code\": \"CLINIBASE-HULL\", \"nom\": \"Clinibase\", \"systemeSource\": \"CLINIBASE\", "
                + "\"installationId\": \"" + installation + "\", \"typeDossier\": \"DOSSIER\", \"typeProvincial\": \"NAM\"}");
        recevoir(Hl7Fabrique.adt("A01", "D-ADM").identifiants(DOSSIER).texte("202610280800"));
        patient = proprietaire().sql("SELECT patient_id FROM parcours.sejour WHERE locataire_id = ?").params(locataire).query(String.class)
                .single();
    }

    /** CA-1 : un A03 portant PID-29 et PID-30 crée un décès reçu, cause à compléter, imputabilité indéterminée. */
    @Test
    void doitCreerLeDecesRecuDeLADT() throws Exception {
        // Arrange
        recevoir(Hl7Fabrique.adt("A03", "D-SOR").identifiants(DOSSIER).deces("202611011415", "Y", "", "").texte("202611011500"));

        // Act
        ResultActions reponse = lire(conseillere, deces());

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.deces.date").value("2026-11-01"))
                .andExpect(jsonPath("$.deces.cause").doesNotExist()).andExpect(jsonPath("$.deces.imputabilite").value("INDETERMINEE"))
                .andExpect(jsonPath("$.deces.installationId").value(installation))
                .andExpect(jsonPath("$.deces.declarePar").value("hl7:CLINIBASE"))
                .andExpect(jsonPath("$.deces.origine.date").value("INTERFACE")).andExpect(jsonPath("$.deces.origine.cause").doesNotExist());
    }

    /** CA-2 : PV1-36 = 20 traduit par la correspondance désignée : décès à la date de sortie. */
    @Test
    void doitRetenirLaDispositionDeSortieTraduiteParLeTenant() throws Exception {
        // Arrange
        String catalogue = JsonPath.read(creer("/api/v1/referentiels/catalogues", "{\"code\": \"disposition-deces\", "
                + "\"libelles\": {\"fr-CA\": \"Dispositions de décès\"}}").andReturn().getResponse().getContentAsString(), "$.id");
        String decede = JsonPath.read(creer("/api/v1/referentiels/catalogues/" + catalogue + "/valeurs", "{\"code\": \"DECEDE\", "
                + "\"libelles\": {\"fr-CA\": \"Décédé\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}").andReturn().getResponse()
                .getContentAsString(), "$.id");
        creer("/api/v1/referentiels/catalogues/" + catalogue + "/correspondances", "{\"systemeSource\": \"CLINIBASE\", "
                + "\"codeSource\": \"20\", \"valeurId\": \"" + decede + "\", \"effetDu\": \"2020-01-01\"}");
        mvc.perform(post("/api/v1/referentiels/designations").header(HttpHeaders.AUTHORIZATION, administrateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"role\": \"mortalite.disposition-deces\", \"catalogueId\": \""
                        + catalogue + "\"}")).andExpect(status().isNoContent());
        recevoir(Hl7Fabrique.adt("A03", "D-SOR").identifiants(DOSSIER).deces("", "", "20", "").texte("202611021000"));

        // Act
        ResultActions reponse = lire(conseillere, deces());

        // Assert
        reponse.andExpect(jsonPath("$.deces.date").value("2026-11-02")).andExpect(jsonPath("$.deces.origine.date").value("INTERFACE"));
    }

    @Test
    void doitIgnorerUneDispositionSansCorrespondance() throws Exception {
        // Arrange
        recevoir(Hl7Fabrique.adt("A03", "D-SOR").identifiants(DOSSIER).deces("", "", "01", "").texte("202611021000"));

        // Act
        ResultActions reponse = lire(conseillere, deces());

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.deces").doesNotExist());
    }

    /** CA-3 : la date de l'ADT remplace la date saisie, conservée ; la cause saisie reste. */
    @Test
    void doitFaireFoiPourLaDateEnConservantLaSaisie() throws Exception {
        // Arrange
        envoyer(conseillere, deces(), "{\"installationId\": \"" + installation + "\", \"date\": \"2026-10-31\", "
                + "\"cause\": \"Choc septique\", \"imputabilite\": \"ATTRIBUABLE\"}").andExpect(status().isCreated());
        recevoir(Hl7Fabrique.adt("A08", "D-MAJ").identifiants(DOSSIER).deces("20261101", "Y", "", "R57^Choc").texte("202611020900"));

        // Act
        ResultActions reponse = lire(conseillere, deces());

        // Assert
        reponse.andExpect(jsonPath("$.deces.date").value("2026-11-01")).andExpect(jsonPath("$.deces.cause").value("Choc septique"))
                .andExpect(jsonPath("$.deces.origine.date").value("INTERFACE")).andExpect(jsonPath("$.deces.origine.cause").value("SAISIE"))
                .andExpect(jsonPath("$.deces.origine.dateSaisieRemplacee").value("2026-10-31"))
                .andExpect(jsonPath("$.deces.origine.modifiePar").value("hl7:CLINIBASE"));
    }

    /** CA-4 : le complément saisit la cause et l'imputabilité ; la date reste celle de l'ADT ; le rapport compte l'attribuable. */
    @Test
    void doitCompleterUnDecesRecu() throws Exception {
        // Arrange
        recevoir(Hl7Fabrique.adt("A03", "D-SOR").identifiants(DOSSIER).deces("20261101", "Y", "", "").texte("202611011500"));
        String id = JsonPath.read(lire(conseillere, deces()).andReturn().getResponse().getContentAsString(), "$.deces.id");

        // Act
        ResultActions reponse = envoyer(conseillere, deces() + "/" + id + "/complement",
                "{\"cause\": \"Pneumonie\", \"imputabilite\": \"ATTRIBUABLE\"}");

        // Assert
        reponse.andExpect(status().isNoContent());
        lire(conseillere, deces()).andExpect(jsonPath("$.deces.date").value("2026-11-01")).andExpect(jsonPath("$.deces.cause").value("Pneumonie"))
                .andExpect(jsonPath("$.deces.origine.cause").value("SAISIE")).andExpect(jsonPath("$.deces.origine.date").value("INTERFACE"));
        lire(conseillere, "/api/v1/mortalite/rapport?debut=2026-11-01&fin=2026-11-30").andExpect(jsonPath("$.totaux.attribuables").value(1))
                .andExpect(jsonPath("$.lignes.elements[0].deces.origine.date").value("INTERFACE"));
    }

    @Test
    void doitSignalerLesErreursDuComplementEtExigerLaPermission() throws Exception {
        // Arrange
        recevoir(Hl7Fabrique.adt("A03", "D-SOR").identifiants(DOSSIER).deces("20261101", "Y", "", "").texte("202611011500"));
        String complement = deces() + "/" + JsonPath.read(lire(conseillere, deces()).andReturn().getResponse().getContentAsString(),
                "$.deces.id") + "/complement";

        // Act
        ResultActions reponse = envoyer(conseillere, complement, "{\"cause\": \" \"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("cause"))
                .andExpect(jsonPath("$.erreurs[1].champ").value("imputabilite"));
        envoyer(Jetons.porteur(locataire, "mortalite.lire"), complement, "{}").andExpect(status().isForbidden());
        envoyer(Jetons.porteur(UUID.randomUUID(), "mortalite.declarer"), complement,
                "{\"cause\": \"Pneumonie\", \"imputabilite\": \"ATTRIBUABLE\"}").andExpect(status().isNotFound());
    }

    private String deces() {
        return "/api/v1/patients/" + patient + "/deces";
    }

    private void recevoir(String message) throws Exception {
        mvc.perform(post("/api/v1/integration/connecteurs/CLINIBASE-HULL/messages").header(HttpHeaders.AUTHORIZATION, moteur)
                .contentType(MediaType.TEXT_PLAIN).content(message)).andExpect(jsonPath("$.statut").value("TRAITE"));
    }

    private ResultActions creer(String chemin, String corps) throws Exception {
        return envoyer(administrateur, chemin, corps).andExpect(status().isCreated());
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }
}
