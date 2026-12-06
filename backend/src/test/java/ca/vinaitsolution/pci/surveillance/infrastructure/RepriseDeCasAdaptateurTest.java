package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.doublure.RepriseDeCasContrat;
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

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrat de la reprise des cas contre l'adaptateur transactionnel ({@code REQUIRES_NEW}) et PostgreSQL réel (ST-49) : le tenant est
 * préparé par l'API (catalogues, correspondances, désignations, installations, patient), sous la RLS forcée. R-8 : un cas repris
 * survit à l'échec d'une transaction englobante. CA-8 : la reprise ne publie aucun événement et ne prépare aucune transmission.
 */
@RecordApplicationEvents
class RepriseDeCasAdaptateurTest extends IntegrationPostgres implements RepriseDeCasContrat {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";

    @Autowired
    private RepriseDeCas reprise;

    @Autowired
    private PlatformTransactionManager transactions;

    @Autowired
    private ApplicationEvents evenements;

    @Override
    public RepriseDeCas reprise() {
        return reprise;
    }

    @Override
    public Tenant preparer() {
        UUID locataire = UUID.randomUUID();
        String jeton = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer", "organisation.lire",
                "organisation.administrer", "patient.lire", "patient.creer", "surveillance.administrer");
        try {
            envoyer(jeton, "/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                    + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                    + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
            idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + OUVERTE + "\", \"nom\": \"Hull\", \"activeDu\": \"2020-01-01\"}"));
            String fermee = idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + FERMEE + "\", \"nom\": \"Ancien\", "
                    + "\"activeDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/installations/" + fermee + "/fermeture", "{\"date\": \"2021-01-01\"}").andExpect(status().isNoContent());
            String patient = idCree(envoyer(jeton, "/api/v1/patients", "{\"nom\": \"Fictif\", \"prenom\": \"Reprise\", "
                    + "\"dateNaissance\": \"1985-04-12\", \"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"FICT85041299\"}]}"));
            String programmes = catalogue(jeton, "programme", PROGRAMME);
            String etats = catalogue(jeton, "etat-cas", ETAT);
            envoyer(jeton, "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}")
                    .andExpect(status().isNoContent());
            envoyer(jeton, "/api/v1/surveillance/parametres/workflow/catalogues", "{\"catalogueEtatsId\": \"" + etats + "\"}")
                    .andExpect(status().isNoContent());
            return new Tenant(new LocataireId(locataire), UUID.fromString(patient));
        } catch (Exception echec) {
            throw new IllegalStateException(echec);
        }
    }

    @Test
    void doitConserverLeCasReprisQuandLaTransactionEnglobanteEchoue() {
        // Arrange
        Tenant tenant = preparer();
        CasReprisVue reussi = new CasReprisVue(tenant.patient(), new CasReprisVue.Source(SYSTEME, OUVERTE, PROGRAMME, ETAT), DEBUT,
                PILOTE);
        CasReprisVue refuse = new CasReprisVue(tenant.patient(), new CasReprisVue.Source(SYSTEME, FERMEE, PROGRAMME, ETAT),
                DEBUT.plusDays(1), PILOTE);
        TransactionTemplate englobante = new TransactionTemplate(transactions);

        // Act
        Throwable echec = catchThrowable(() -> englobante.executeWithoutResult(statut -> {
            reprise.reprendre(tenant.locataire(), reussi);
            reprise.reprendre(tenant.locataire(), refuse);
        }));

        // Assert
        assertThat(echec).isInstanceOf(ValidationEchouee.class);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    /** CA-8 : un cas repris est historique — ni décision consignée, ni événement publié, ni transmission SI-SPIN préparée. */
    @Test
    void doitNePublierAucunEvenementNiPreparerDeTransmission() {
        // Arrange
        Tenant tenant = preparer();
        CasReprisVue repris = new CasReprisVue(tenant.patient(), new CasReprisVue.Source(SYSTEME, OUVERTE, PROGRAMME, ETAT),
                LocalDate.parse("2026-01-10"), PILOTE);
        evenements.clear();

        // Act
        reprise.reprendre(tenant.locataire(), repris);

        // Assert
        assertThat(evenements.stream()).isEmpty();
        assertThat(compter("SELECT count(*) FROM surveillance.decision_cas WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(compter("SELECT count(*) FROM transmission.transmission WHERE locataire_id = :locataire", tenant)).isZero();
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Override
    public long nombre(Tenant tenant) {
        return proprietaire().sql("SELECT count(*) FROM surveillance.cas WHERE locataire_id = :locataire AND patient_id = :patient")
                .param("locataire", tenant.locataire().valeur()).param("patient", tenant.patient()).query(Long.class).single();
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
