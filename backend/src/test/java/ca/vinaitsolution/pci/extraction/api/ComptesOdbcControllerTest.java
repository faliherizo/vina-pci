package ca.vinaitsolution.pci.extraction.api;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-74 CA-2 et ST-77 de bout en bout sur PostgreSQL réel : le pilote crée, liste, renouvelle et révoque les comptes ODBC de son
 * tenant ; le rattachement Entra y est refusé par un code stable (mode non offert) et une identité hors motif par un 400 sur son champ ; le
 * mot de passe n'est rendu qu'une fois, sans mise en cache ; chaque geste est au journal de configuration, sans le mot de passe ; sans
 * la permission ou dans un autre tenant, rien n'est accessible.
 */
class ComptesOdbcControllerTest extends IntegrationPostgres {

    private static final String COMPTES = "/api/v1/extraction/comptes-odbc";
    private final UUID locataire = UUID.randomUUID();
    private final String pilote = Jetons.porteur(locataire, "extraction.odbc.gerer");
    private final String analyste = Jetons.porteur(locataire, "extraction.utiliser");
    private final String voisin = Jetons.porteur(UUID.randomUUID(), "extraction.odbc.gerer");

    @Test
    void doitRemettreLeMotDePasseUneFoisSansMiseEnCache() throws Exception {
        // Act
        ResultActions reponse = creer(pilote, "Power BI de la direction");

        // Assert
        reponse.andExpect(status().isCreated()).andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(jsonPath("$.nom").value(org.hamcrest.Matchers.matchesPattern("odbc_[0-9a-f]{16}")))
                .andExpect(jsonPath("$.motDePasse").value(org.hamcrest.Matchers.matchesPattern("[A-Za-z0-9_-]{43}")));
    }

    @Test
    void doitListerLesComptesSansMotDePasseAvecLePointDAcces() throws Exception {
        // Arrange
        String nom = nom(creer(pilote, "Excel"));

        // Act
        ResultActions reponse = lister(pilote);

        // Assert
        reponse.andExpect(status().isOk()).andExpect(jsonPath("$.comptes[0].nom").value(nom))
                .andExpect(jsonPath("$.comptes[0].libelle").value("Excel")).andExpect(jsonPath("$.comptes[0].motDePasse").doesNotExist())
                .andExpect(jsonPath("$.pointAcces.schema").value("rapports")).andExpect(jsonPath("$.pointAcces.base").value("pci"))
                .andExpect(jsonPath("$.plafond").value(5)).andExpect(jsonPath("$.comptes[0].mode").value("MOT_DE_PASSE"))
                .andExpect(jsonPath("$.modesOfferts").value(org.hamcrest.Matchers.contains("MOT_DE_PASSE")));
    }

    @Test
    void doitRefuserLeRattachementEntraQuandLInstallationNeLOffrePas() throws Exception {
        // Act
        ResultActions reponse = rattacher(pilote, "analyste@organisme.ca");

        // Assert
        reponse.andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.code").value("extraction.compte-odbc-mode-non-offert"));
        lister(pilote).andExpect(jsonPath("$.comptes").isEmpty());
    }

    @Test
    void doitRefuserUneIdentiteEntraHorsMotifSurSonChamp() throws Exception {
        // Act
        ResultActions reponse = rattacher(pilote, "analyste]; DROP USER x; --");

        // Assert
        reponse.andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs[0].champ").value("identite"))
                .andExpect(jsonPath("$.erreurs[0].code").value("extraction.identite-entra-invalide"));
    }

    @Test
    void doitRefuserLeRattachementSansLaPermission() throws Exception {
        // Act
        ResultActions reponse = rattacher(analyste, "analyste@organisme.ca");

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitRetirerLaRevocationParLURL() throws Exception {
        // Arrange
        String nom = nom(creer(pilote, "Excel"));

        // Act
        ResultActions reponse = mvc.perform(post(COMPTES + "/" + nom + "/revocation").header(HttpHeaders.AUTHORIZATION, pilote));

        // Assert
        reponse.andExpect(status().is4xxClientError());
        lister(pilote).andExpect(jsonPath("$.comptes[0].nom").value(nom));
    }

    @Test
    void doitRenouvelerLeMotDePasse() throws Exception {
        // Arrange
        ResultActions cree = creer(pilote, "Excel");
        String nom = nom(cree);
        String ancien = JsonPath.read(cree.andReturn().getResponse().getContentAsString(), "$.motDePasse");

        // Act
        ResultActions reponse = mvc.perform(post(COMPTES + "/" + nom + "/renouvellement").header(HttpHeaders.AUTHORIZATION, pilote));

        // Assert
        reponse.andExpect(status().isOk()).andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(jsonPath("$.nom").value(nom)).andExpect(jsonPath("$.motDePasse").value(org.hamcrest.Matchers.not(ancien)));
    }

    @Test
    void doitRevoquerLeCompte() throws Exception {
        // Arrange
        String nom = nom(creer(pilote, "Excel"));

        // Act
        ResultActions reponse = revoquer(pilote, nom);

        // Assert
        reponse.andExpect(status().isNoContent());
        lister(pilote).andExpect(jsonPath("$.comptes").isEmpty());
    }

    @Test
    void doitTaireLeCompteDUnAutreTenant() throws Exception {
        // Arrange
        String nom = nom(creer(pilote, "Excel"));

        // Act
        ResultActions reponse = revoquer(voisin, nom);

        // Assert
        reponse.andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("extraction.compte-odbc-introuvable"));
    }

    @Test
    void doitRefuserUnNomHorsDuMotif() throws Exception {
        // Act
        ResultActions reponse = revoquer(pilote, "pci_application");

        // Assert
        reponse.andExpect(status().isBadRequest());
    }

    @Test
    void doitRefuserUnCompteAuDelaDuPlafond() throws Exception {
        // Arrange
        IntStream.range(0, 5).forEach(rang -> creerSansErreur("Compte " + rang));

        // Act
        ResultActions reponse = creer(pilote, "De trop");

        // Assert
        reponse.andExpect(status().is4xxClientError()).andExpect(jsonPath("$.code").value("extraction.plafond-comptes-odbc"));
    }

    @Test
    void doitRefuserLaGestionSansLaPermission() throws Exception {
        // Act
        ResultActions reponse = lister(analyste);

        // Assert
        reponse.andExpect(status().isForbidden());
    }

    @Test
    void doitJournaliserChaqueGesteSansLeMotDePasse() throws Exception {
        // Arrange
        ResultActions cree = creer(pilote, "Excel");
        String nom = nom(cree);
        String motDePasse = JsonPath.read(cree.andReturn().getResponse().getContentAsString(), "$.motDePasse");
        mvc.perform(post(COMPTES + "/" + nom + "/renouvellement").header(HttpHeaders.AUTHORIZATION, pilote));
        revoquer(pilote, nom);

        // Act
        List<Map<String, Object>> entrees = proprietaire().sql("SELECT domaine, objet, contenu::text AS contenu FROM "
                + "audit.entree_journal_configuration WHERE locataire_id = ? AND famille = 'extraction.compte-odbc' ORDER BY rang")
                .params(locataire).query().listOfRows();

        // Assert
        assertThat(entrees).extracting(entree -> entree.get("domaine")).containsExactly("extraction.compte-odbc.creer",
                "extraction.compte-odbc.renouveler", "extraction.compte-odbc.revoquer");
        assertThat(entrees).allSatisfy(entree -> assertThat(entree).containsEntry("objet", nom))
                .noneSatisfy(entree -> assertThat((String) entree.get("contenu")).contains(motDePasse));
    }

    private void creerSansErreur(String libelle) {
        try {
            creer(pilote, libelle).andExpect(status().isCreated());
        } catch (Exception echec) {
            throw new IllegalStateException(echec);
        }
    }

    private ResultActions creer(String jeton, String libelle) throws Exception {
        return mvc.perform(post(COMPTES).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON)
                .content("{\"libelle\":\"" + libelle + "\"}"));
    }

    private ResultActions rattacher(String jeton, String identite) throws Exception {
        return mvc.perform(post(COMPTES + "/identites-entra").header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON)
                .content("{\"identite\":\"" + identite + "\",\"libelle\":\"Power BI\"}"));
    }

    private ResultActions revoquer(String jeton, String nom) throws Exception {
        return mvc.perform(post(COMPTES + "/revocation").header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nom\":\"" + nom + "\"}"));
    }

    private ResultActions lister(String jeton) throws Exception {
        return mvc.perform(get(COMPTES).header(HttpHeaders.AUTHORIZATION, jeton));
    }

    private static String nom(ResultActions cree) throws Exception {
        return JsonPath.read(cree.andReturn().getResponse().getContentAsString(), "$.nom");
    }
}
