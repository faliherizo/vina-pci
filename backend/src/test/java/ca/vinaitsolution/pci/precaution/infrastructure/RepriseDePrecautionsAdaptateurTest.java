package ca.vinaitsolution.pci.precaution.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import ca.vinaitsolution.pci.precaution.doublure.RepriseDePrecautionsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrat de la reprise des précautions contre l'adaptateur transactionnel ({@code REQUIRES_NEW}) et PostgreSQL réel (ST-48) : le
 * tenant est préparé par l'API (catalogues, correspondances, désignation, installations, patient), sous la RLS forcée. R-8 : une
 * précaution reprise survit à l'échec d'une transaction englobante.
 */
class RepriseDePrecautionsAdaptateurTest extends IntegrationPostgres implements RepriseDePrecautionsContrat {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";

    @Autowired
    private RepriseDePrecautions reprise;

    @Autowired
    private PlatformTransactionManager transactions;

    @Override
    public RepriseDePrecautions reprise() {
        return reprise;
    }

    @Override
    public Tenant preparer() {
        UUID locataire = UUID.randomUUID();
        String jeton = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer", "organisation.lire",
                "organisation.administrer", "patient.lire", "patient.creer", "precaution.administrer");
        try {
            envoyer(jeton, "/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                    + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                    + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
            idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + ACTIVE + "\", \"nom\": \"Hull\", \"activeDu\": \"2020-01-01\"}"));
            String fermee = idCree(envoyer(jeton, "/api/v1/installations", "{\"code\": \"" + FERMEE + "\", \"nom\": \"Ancien\", "
                    + "\"activeDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/installations/" + fermee + "/fermeture", "{\"date\": \"2021-01-01\"}").andExpect(status().isNoContent());
            String patient = idCree(envoyer(jeton, "/api/v1/patients", "{\"nom\": \"Fictif\", \"prenom\": \"Reprise\", "
                    + "\"dateNaissance\": \"1985-04-12\", \"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"FICT85041299\"}]}"));
            String types = catalogue(jeton, "type-precaution", TYPE);
            String motifs = catalogue(jeton, "motif-precaution", MOTIF);
            String levees = catalogue(jeton, "motif-levee", LEVEE);
            envoyer(jeton, "/api/v1/precaution/parametres", "{\"catalogueTypesId\": \"" + types + "\", \"catalogueMotifsId\": \"" + motifs
                    + "\", \"catalogueMotifsLeveeId\": \"" + levees + "\"}").andExpect(status().isNoContent());
            return new Tenant(new LocataireId(locataire), UUID.fromString(patient));
        } catch (Exception echec) {
            throw new IllegalStateException(echec);
        }
    }

    @Test
    void doitConserverLaPrecautionRepriseQuandLaTransactionEnglobanteEchoue() {
        // Arrange
        Tenant tenant = preparer();
        PrecautionReprisVue reussie = new PrecautionReprisVue(tenant.patient(), new PrecautionReprisVue.Source(SYSTEME, ACTIVE, TYPE, MOTIF),
                DEBUT, Optional.empty());
        PrecautionReprisVue refusee = new PrecautionReprisVue(tenant.patient(), new PrecautionReprisVue.Source(SYSTEME, FERMEE, TYPE, MOTIF),
                DEBUT.plusDays(1), Optional.empty());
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

    @Override
    public long nombre(Tenant tenant) {
        return proprietaire().sql("SELECT count(*) FROM precaution.precaution WHERE locataire_id = :locataire AND patient_id = :patient")
                .param("locataire", tenant.locataire().valeur()).param("patient", tenant.patient()).query(Long.class).single();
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
