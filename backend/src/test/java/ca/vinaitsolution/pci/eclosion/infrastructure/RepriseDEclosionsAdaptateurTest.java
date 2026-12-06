package ca.vinaitsolution.pci.eclosion.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.doublure.RepriseDEclosionsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrat de la reprise des éclosions contre l'adaptateur transactionnel ({@code REQUIRES_NEW}) et PostgreSQL réel (ST-50) : le tenant
 * est préparé par l'API (catalogues, correspondances, désignations, installations), sous la RLS forcée. R-8 : une éclosion reprise
 * survit à l'échec d'une transaction englobante. CA-8 : la reprise ne publie aucun événement, ne rattache aucun cas et ne prépare ni
 * alerte, ni notification, ni transmission.
 */
@RecordApplicationEvents
class RepriseDEclosionsAdaptateurTest extends IntegrationPostgres implements RepriseDEclosionsContrat {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";

    @Autowired
    private RepriseDEclosions reprise;

    @Autowired
    private PlatformTransactionManager transactions;

    @Autowired
    private ApplicationEvents evenements;

    @Override
    public RepriseDEclosions reprise() {
        return reprise;
    }

    @Override
    public Tenant preparer() {
        UUID locataire = UUID.randomUUID();
        String jeton = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer", "organisation.lire",
                "organisation.administrer", "eclosion.administrer");
        try {
            idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + OUVERTE + "\", \"nom\": \"Hull\", \"activeDu\": \"2020-01-01\"}"));
            String fermee = idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + FERMEE + "\", \"nom\": \"Ancien\", "
                    + "\"activeDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/installations/" + fermee + "/fermeture", "{\"date\": \"2021-01-01\"}").andExpect(status().isNoContent());
            String propre = RepriseDEclosionsContrat.codePropre();
            idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + propre + "\", \"nom\": \"Propre\", \"activeDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/eclosions/parametres/catalogues", "{\"catalogueCategoriesId\": \"" + catalogue(jeton, "categorie", CATEGORIE)
                    + "\", \"catalogueAgentsId\": \"" + catalogue(jeton, "agent", AGENT) + "\", \"catalogueMesuresId\": \""
                    + catalogue(jeton, "mesure", MESURE) + "\"}").andExpect(status().isNoContent());
            return new Tenant(new LocataireId(locataire), propre);
        } catch (Exception echec) {
            throw new IllegalStateException(echec);
        }
    }

    @Test
    void doitConserverLEclosionRepriseQuandLaTransactionEnglobanteEchoue() {
        // Arrange
        Tenant tenant = preparer();
        EclosionReprisVue reussie = eclosion("SPI-R8-1", OUVERTE);
        EclosionReprisVue refusee = eclosion("SPI-R8-2", "INCONNUE");
        TransactionTemplate englobante = new TransactionTemplate(transactions);

        // Act
        Throwable echec = catchThrowable(() -> englobante.executeWithoutResult(statut -> {
            reprise.reprendre(tenant.locataire(), reussie);
            reprise.reprendre(tenant.locataire(), refusee);
        }));

        // Assert
        assertThat(echec).isInstanceOf(ValidationEchouee.class);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    /** CA-8 : une éclosion reprise est historique — aucun événement, aucun rattachement, aucune alerte, notification ni transmission. */
    @Test
    void doitNePublierAucunEvenementNiRattacherDeCas() {
        // Arrange
        Tenant tenant = preparer();
        evenements.clear();

        // Act
        reprise.reprendre(tenant.locataire(), eclosion("SPI-CA8", OUVERTE));

        // Assert
        assertThat(evenements.stream()).isEmpty();
        assertThat(compter("SELECT count(*) FROM eclosion.rattachement WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(compter("SELECT count(*) FROM alerte.alerte WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(compter("SELECT count(*) FROM notification.notification WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(compter("SELECT count(*) FROM transmission.transmission WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(compter("SELECT count(*) FROM eclosion.eclosion WHERE locataire_id = :locataire AND repris_de = 'SPI' "
                + "AND version = 0", tenant)).isEqualTo(1);
    }

    @Override
    public long nombre(Tenant tenant) {
        return compter("SELECT count(*) FROM eclosion.eclosion WHERE locataire_id = :locataire", tenant);
    }

    private static EclosionReprisVue eclosion(String numero, String installation) {
        return new EclosionReprisVue(numero, new EclosionReprisVue.Source(SYSTEME, List.of(installation), CATEGORIE, Optional.empty(),
                List.of()), new EclosionReprisVue.Periode(DEBUT, Optional.empty()), PILOTE);
    }

    private static long compter(String requete, Tenant tenant) {
        return proprietaire().sql(requete).param("locataire", tenant.locataire().valeur()).query(Long.class).single();
    }

    /** Catalogue d'une seule valeur et sa correspondance depuis le système source du contrat. */
    private String catalogue(String jeton, String code, String codeSource) throws Exception {
        String catalogue = idCree(envoyer(jeton, CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}"));
        String valeur = idCree(envoyer(jeton, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + codeSource
                + "\", \"libelles\": {\"fr-CA\": \"" + codeSource + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
        idCree(envoyer(jeton, CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \"" + SYSTEME + "\", \"codeSource\": \""
                + codeSource + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
        return catalogue;
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
