package ca.vinaitsolution.pci.alerte.infrastructure;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.doublure.RepriseDePortagesContrat;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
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
 * Contrat de la reprise des portages contre l'adaptateur transactionnel ({@code REQUIRES_NEW}) et PostgreSQL réel (ST-47) : chaque
 * tenant est préparé par l'API (catalogue des agents, correspondance, désignation, patient), sous la RLS forcée.
 */
class RepriseDePortagesAdaptateurTest extends IntegrationPostgres implements RepriseDePortagesContrat {

    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";

    @Autowired
    private RepriseDePortages reprise;

    @Override
    public RepriseDePortages reprise() {
        return reprise;
    }

    @Override
    public Tenant preparer() {
        UUID locataire = UUID.randomUUID();
        String jeton = Jetons.porteur(locataire, "referentiel.lire", "referentiel.administrer", "patient.lire", "patient.creer",
                "alerte.administrer");
        try {
            envoyer(jeton, "/api/v1/referentiels/types-identifiant", "{\"code\": \"NAM\", \"libelles\": {\"fr-CA\": \"NAM\"}, "
                    + "\"portee\": \"LOCATAIRE\", \"algorithmeValidation\": \"AUCUNE\", \"sensibilite\": \"MODEREE\", "
                    + "\"caracteresVisibles\": 4, \"estUnique\": true, \"exigeMotifDemasquage\": false}");
            String patient = idCree(envoyer(jeton, "/api/v1/patients", "{\"nom\": \"Fictif\", \"prenom\": \"Portage\", "
                    + "\"dateNaissance\": \"1985-04-12\", \"identifiants\": [{\"codeType\": \"NAM\", \"valeur\": \"FICT85041299\"}]}"));
            String agents = idCree(envoyer(jeton, CATALOGUES, "{\"code\": \"agents\", \"libelles\": {\"fr-CA\": \"Agents\"}}"));
            String valeur = idCree(envoyer(jeton, CATALOGUES + "/" + agents + "/valeurs", "{\"code\": \"" + AGENT
                    + "\", \"libelles\": {\"fr-CA\": \"" + AGENT + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}"));
            idCree(envoyer(jeton, CATALOGUES + "/" + agents + "/correspondances", "{\"systemeSource\": \"" + SYSTEME + "\", \"codeSource\": \""
                    + AGENT + "\", \"valeurId\": \"" + valeur + "\", \"effetDu\": \"2020-01-01\"}"));
            envoyer(jeton, "/api/v1/alertes/parametres", "{\"catalogueAgentsId\": \"" + agents + "\"}").andExpect(status().isNoContent());
            return new Tenant(new LocataireId(locataire), UUID.fromString(patient));
        } catch (Exception echec) {
            throw new IllegalStateException(echec);
        }
    }

    @Override
    public long nombre(Tenant tenant) {
        return proprietaire().sql("SELECT count(*) FROM alerte.portage WHERE locataire_id = :locataire AND patient_id = :patient")
                .param("locataire", tenant.locataire().valeur()).param("patient", tenant.patient()).query(Long.class).single();
    }

    private ResultActions envoyer(String jeton, String chemin, String corps) throws Exception {
        return mvc.perform(post(chemin).header(HttpHeaders.AUTHORIZATION, jeton).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String idCree(ResultActions reponse) throws Exception {
        return JsonPath.read(reponse.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }
}
