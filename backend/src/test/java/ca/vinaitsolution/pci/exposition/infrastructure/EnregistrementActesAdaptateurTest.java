package ca.vinaitsolution.pci.exposition.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.doublure.EnregistrementActesContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrat du port publié {@link EnregistrementActes} contre l'adaptateur réel (ST-46) : gestionnaire, référentiel et Spring Data JPA
 * sur PostgreSQL. Les correspondances sont configurées par l'API du référentiel, comme le ferait le pilote du tenant.
 */
class EnregistrementActesAdaptateurTest extends IntegrationPostgres implements EnregistrementActesContrat {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String[] PERMISSIONS = {"referentiel.lire", "referentiel.administrer", "exposition.administrer"};
    private final UUID tenant = UUID.randomUUID();
    private final UUID tenantVoisin = UUID.randomUUID();
    private final String administrateur = Jetons.porteur(tenant, PERMISSIONS);
    private final String administrateurVoisin = Jetons.porteur(tenantVoisin, PERMISSIONS);

    @Autowired
    private EnregistrementActes enregistrement;

    @Override
    public EnregistrementActes enregistrement() {
        return enregistrement;
    }

    @Override
    public LocataireId locataire() {
        return new LocataireId(tenant);
    }

    @Override
    public LocataireId voisin() {
        return new LocataireId(tenantVoisin);
    }

    @Override
    public void correspondance(LocataireId locataire, String code) {
        String jeton = locataire.valeur().equals(tenant) ? administrateur : administrateurVoisin;
        try {
            String types = idCree(envoyer(jeton, CATALOGUES, "{\"code\": \"types-exposition\", \"libelles\": {\"fr-CA\": \"Types\"}}"));
            String valeur = idCree(envoyer(jeton, CATALOGUES + "/" + types + "/valeurs", "{\"code\": \"INTERVENTION\", "
                    + "\"libelles\": {\"fr-CA\": \"Intervention\", \"en-CA\": \"Surgery\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
            idCree(envoyer(jeton, CATALOGUES + "/" + types + "/correspondances", "{\"systemeSource\": \"" + SOURCE + "\", \"codeSource\": \""
                    + code + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/expositions/parametres/catalogue", "{\"catalogueTypesId\": \"" + types + "\"}")
                    .andExpect(status().isNoContent());
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
