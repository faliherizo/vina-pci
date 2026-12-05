package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.domaine.entite.CleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CleExtractionId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.Emission;
import ca.vinaitsolution.pci.extraction.domaine.valeur.JetonCleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.JournalCapture;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-45 (ADR 0049, B.2.5) de bout en bout sur PostgreSQL réel : la personne émet une clé, Excel lit le flux des cas avec cette clé, et la
 * clé n'ouvre rien d'autre ; révoquée, échue, falsifiée, présentée dans un autre tenant ou privée de sa permission, elle est refusée ;
 * seule sa propriétaire la voit et la révoque. Un test par comportement.
 */
class ExtractionControllerTest extends IntegrationPostgres {

    private static final String CLES = "/api/v1/extraction/cles";
    private static final String CHEMIN_FLUX_CAS = "/api/v1/analytique/flux/cas";
    private static final String FLUX_CAS = CHEMIN_FLUX_CAS + "?debut=2026-01-01&fin=2026-06-30&programmeId=" + UUID.randomUUID();
    private final UUID locataire = UUID.randomUUID();
    private final String analyste = Jetons.porteur(locataire, "extraction.utiliser", "analytique.lire");
    private final String collegue = Jetons.porteur(locataire, "extraction.utiliser");
    /** Même sujet que la propriétaire d'une clé dont le rôle a perdu « extraction.utiliser ». */
    private final String lecteur = Jetons.porteur(locataire, "analytique.lire");
    private final String operateur = Jetons.porteurPlateforme("plateforme.locataires.lire", "plateforme.locataires.administrer");

    @Autowired
    private CleExtractionRepository cles;

    @Autowired
    private GenerateurSecret secrets;

    @Test
    void doitRemettreLaCleUneFoisSansMiseEnCache() throws Exception {
        // Act
        ResultActions reponse = emettre(analyste, "{\"libelle\":\"Classeur mensuel\",\"joursValidite\":7}");

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.cle").value(startsWith("pci_ext_" + locataire + "_")));
    }

    @Test
    void doitListerLesClesDeLaPersonneSansSecret() throws Exception {
        // Arrange
        emettre(analyste, "{\"libelle\":\"Classeur mensuel\"}");

        // Act
        ResultActions reponse = lire(analyste, CLES);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].libelle").value("Classeur mensuel"))
                .andExpect(jsonPath("$.elements[0].etat").value("ACTIVE"))
                .andExpect(jsonPath("$.elements[0].cle").doesNotExist());
    }

    @Test
    void doitTaireLesClesDUneAutrePersonne() throws Exception {
        // Arrange
        emettre(analyste, "{\"libelle\":\"Classeur mensuel\"}");

        // Act
        ResultActions reponse = lire(collegue, CLES);

        // Assert
        reponse.andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void doitOuvrirLeFluxDesCasDeIdentifieAExcel() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"));
    }

    @Test
    void doitConsignerLaDerniereUtilisation() throws Exception {
        // Arrange
        lire(cle(analyste), FLUX_CAS).andExpect(status().isOk());

        // Act
        ResultActions reponse = lire(analyste, CLES);

        // Assert
        reponse.andExpect(jsonPath("$.elements[0].derniereUtilisation").isNotEmpty());
    }

    @Test
    void doitConsignerAuSiemChaqueLectureServieAvecLaCleEtLaRoute() throws Exception {
        // Arrange
        String cle = cle(analyste);
        String id = id(analyste);
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        lire(cle, FLUX_CAS).andExpect(status().isOk());

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().extracting(JournalCapture::champs).satisfies(champs -> assertThat(champs)
                .containsEntry("event.action", "extraction-lue").containsEntry("event.outcome", "success")
                .containsEntry("pci.extraction.cle", id).containsEntry("pci.extraction.route", CHEMIN_FLUX_CAS)
                .containsEntry("organization.id", locataire.toString()));
    }

    @Test
    void doitNePasConsignerDeLectureQuandLaRequeteEstRefusee() throws Exception {
        // Arrange
        String cle = cle(collegue);
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        lire(cle, FLUX_CAS).andExpect(status().isForbidden());

        // Assert
        capture.close();
        assertThat(capture.lignes()).extracting(JournalCapture::champs)
                .noneSatisfy(champs -> assertThat(champs).containsEntry("event.action", "extraction-lue"));
    }

    @Test
    void doitNePasConsignerDeLectureQuandLaRequeteEstInvalide() throws Exception {
        // Arrange
        String cle = cle(analyste);
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        lire(cle, CHEMIN_FLUX_CAS).andExpect(status().isBadRequest());

        // Assert
        capture.close();
        assertThat(capture.lignes()).extracting(JournalCapture::champs)
                .noneSatisfy(champs -> assertThat(champs).containsEntry("event.action", "extraction-lue"));
    }

    @Test
    void doitFermerALaCleLaListeDesCles() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = lire(cle, CLES);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitFermerALaCleLesRoutesDeLAnalytiqueHorsDesFlux() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = lire(cle, "/api/v1/analytique/indicateurs");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitInterdireAUneCleDEmettreUneAutreCle() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = emettre(cle, "{\"libelle\":\"Rebond\"}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitInterdireAUneCleToutAutreVerbeQueLaLectureSurUnFlux() throws Exception {
        // Arrange
        String cle = cle(analyste);

        // Act
        ResultActions reponse = mvc.perform(post(FLUX_CAS).header(HttpHeaders.AUTHORIZATION, cle));

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitBornerLaCleAuxPermissionsDeSaProprietaire() throws Exception {
        // Arrange
        String cle = cle(collegue);

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    /** La personne détient une clé, mais son rôle ne porte plus « extraction.utiliser » (retrait par un administrateur). */
    @Test
    void doitCouperLaCleDUnePersonnePriveeDeLaPermissionDesCles() throws Exception {
        // Arrange
        String cle = cleEnregistree(new LocataireId(locataire), new Acteur(Jetons.sujet("analytique.lire")), Instant.now().plus(Duration.ofDays(7)));

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitCouperLesClesQuandLeTenantDesactiveLeModuleExtraction() throws Exception {
        // Arrange
        String cle = cle(analyste);
        modulesInactifs("[\"extraction\"]").andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRefuserUneCleRevoquee() throws Exception {
        // Arrange
        String cle = cle(analyste);
        revoquer(analyste, id(analyste)).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserUneCleAuSecretFalsifie() throws Exception {
        // Arrange
        String cle = cle(analyste);
        String falsifiee = cle.substring(0, cle.indexOf('.') + 1) + "secret-falsifie-de-quarante-trois-caracteres";

        // Act
        ResultActions reponse = lire(falsifiee, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserUneCleIllisible() throws Exception {
        // Act
        ResultActions reponse = lire("Bearer pci_ext_illisible", FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserUneCleEchue() throws Exception {
        // Arrange
        String cle = cleEnregistree(new LocataireId(locataire), new Acteur(Jetons.sujet("extraction.utiliser", "analytique.lire")),
                Instant.now().minus(Duration.ofMinutes(1)));

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    /** Identifiant et secret valides, mais l'UUID du tenant de la clé est remplacé par celui d'un autre tenant inscrit. */
    @Test
    void doitRefuserUneClePresenteeDansUnAutreTenant() throws Exception {
        // Arrange
        UUID autre = UUID.randomUUID();
        Jetons.porteur(autre, "extraction.utiliser", "analytique.lire");
        String cle = cle(analyste);
        String substituee = cle.replace(locataire.toString(), autre.toString());

        // Act
        ResultActions reponse = lire(substituee, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitRefuserLaCleDUnTenantSuspendu() throws Exception {
        // Arrange
        String cle = cle(analyste);
        mvc.perform(post("/api/v1/plateforme/locataires/" + locataire + "/suspension").header(HttpHeaders.AUTHORIZATION, operateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"motif\": \"Contrat échu\"}")).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(cle, FLUX_CAS);

        // Assert
        reponse.andExpect(status().isUnauthorized());
    }

    @Test
    void doitMarquerRevoqueeUneCleRevoquee() throws Exception {
        // Arrange
        cle(analyste);
        revoquer(analyste, id(analyste)).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = lire(analyste, CLES);

        // Assert
        reponse.andExpect(jsonPath("$.elements[0].etat").value("REVOQUEE"));
    }

    @Test
    void doitRefuserUneSecondeRevocation() throws Exception {
        // Arrange
        cle(analyste);
        String id = id(analyste);
        revoquer(analyste, id).andExpect(status().isNoContent());

        // Act
        ResultActions reponse = revoquer(analyste, id);

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("extraction.cle-deja-revoquee"));
    }

    @Test
    void doitTaireLaCleDUneAutrePersonne() throws Exception {
        // Arrange
        cle(analyste);
        String id = id(analyste);

        // Act
        ResultActions reponse = revoquer(collegue, id);

        // Assert
        reponse.andExpect(status().isNotFound());
    }

    @Test
    void doitExigerLaPermissionDesClesPourEmettre() throws Exception {
        // Act
        ResultActions reponse = emettre(lecteur, "{\"libelle\":\"Sans droit\"}");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitExigerUnLibelle() throws Exception {
        // Act
        ResultActions reponse = emettre(analyste, "{\"libelle\":\" \"}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("libelle"));
    }

    @Test
    void doitBornerLaDureeDeValiditeA90Jours() throws Exception {
        // Act
        ResultActions reponse = emettre(analyste, "{\"libelle\":\"Trimestre\",\"joursValidite\":91}");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("joursValidite"));
    }

    @Test
    void doitPlafonnerLesClesActivesDUnePersonne() throws Exception {
        // Arrange
        atteindreLePlafond();

        // Act
        ResultActions reponse = emettre(analyste, "{\"libelle\":\"Classeur de trop\"}");

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("extraction.plafond-cles"));
    }

    private void atteindreLePlafond() throws Exception {
        for (int rang = 0; rang < CleExtraction.ACTIVES_MAXIMALES; rang++) {
            emettre(analyste, "{\"libelle\":\"Classeur " + rang + "\"}").andExpect(status().isCreated());
        }
    }

    private String cle(String jeton) throws Exception {
        return "Bearer " + JsonPath.read(emettre(jeton, "{\"libelle\":\"Classeur\"}").andReturn().getResponse().getContentAsString(), "$.cle");
    }

    /** Clé inscrite directement dans le dépôt : pour une propriétaire ou une échéance qu'aucune émission ne permet. */
    private String cleEnregistree(LocataireId tenant, Acteur proprietaire, Instant echeance) {
        SecretCle secret = secrets.nouveau();
        CleExtractionId id = new CleExtractionId(UUID.randomUUID());
        cles.ajouter(CleExtraction.emettre(id, new Emission(tenant, proprietaire, new LibelleCle("Classeur"),
                echeance.minus(Duration.ofDays(30)), echeance), secrets.empreinte(secret)));
        return "Bearer " + new JetonCleExtraction(tenant, id, secret).texte();
    }

    private String id(String jeton) throws Exception {
        return JsonPath.read(lire(jeton, CLES).andReturn().getResponse().getContentAsString(), "$.elements[0].id");
    }

    private ResultActions emettre(String jeton, String corps) throws Exception {
        return mvc.perform(post(CLES).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions revoquer(String jeton, String id) throws Exception {
        return mvc.perform(post(CLES + "/" + id + "/revocation").header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions lire(String jeton, String chemin) throws Exception {
        return mvc.perform(get(chemin).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private ResultActions modulesInactifs(String inactifs) throws Exception {
        return mvc.perform(post("/api/v1/plateforme/locataires/" + locataire + "/modules").header(HttpHeaders.AUTHORIZATION, operateur)
                .contentType(MediaType.APPLICATION_JSON).content("{\"inactifs\": " + inactifs + "}"));
    }
}
