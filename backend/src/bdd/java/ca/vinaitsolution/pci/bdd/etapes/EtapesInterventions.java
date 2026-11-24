package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import io.cucumber.java.fr.Étantdonné;
import tools.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Interventions chirurgicales et taux d'ISO ventilés (ST-21 ; grille A.1.7.3, A.4.7, A.1.3 ; ADR 0033) : type d'exposition des
 * interventions, interventions saisies avec chirurgien et type de chirurgie, indicateur rapporté aux interventions. Jeu : {@code interventions.json}.
 */
public class EtapesInterventions {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("interventions");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;

    public EtapesInterventions(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("le type d'exposition « intervention » dénombré en interventions, paramétré par la pilote")
    public void leTypeIntervention() {
        String pilote = profils.jeton("pilote");
        String catalogue = communes.creer(pilote, CATALOGUES, "{\"code\": \"" + JEU.texte("/catalogue") + "\", \"libelles\": {\"fr-CA\": \"Types\"}}");
        String type = communes.creer(pilote, CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + JEU.texte("/type")
                + "\", \"libelles\": {\"fr-CA\": \"Intervention\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}");
        monde.retenir("type intervention", type);
        verifier(api.envoyer(pilote, "/api/v1/expositions/parametres/catalogue", "{\"catalogueTypesId\": \"" + catalogue + "\"}"));
        verifier(api.envoyer(pilote, "/api/v1/expositions/parametres/denombrements", "{\"denombrements\": [{\"typeId\": \"" + type
                + "\", \"mode\": \"EVENEMENTS\"}]}"));
    }

    @Étantdonné("les interventions du jeu saisies par la conseillère pour le patient à Hull, avec chirurgien et type de chirurgie")
    public void lesInterventionsSaisies() {
        String patient = ContexteBdd.base().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", monde.locataire()).query(String.class).single();
        for (JsonNode intervention : JEU.noeud("/interventions")) {
            communes.creer(profils.jeton("conseillère PCI"), "/api/v1/patients/" + patient + "/expositions", "{\"typeId\": \""
                    + monde.identifiant("type intervention") + "\", \"installationId\": \"" + monde.identifiant("installation HULL")
                    + "\", \"debut\": \"" + intervention.get("debut").asString() + "\", \"chirurgienCode\": \"" + intervention.get("chirurgien").asString()
                    + "\", \"chirurgienNom\": \"" + intervention.get("nom").asString() + "\", \"typeChirurgie\": \""
                    + intervention.get("typeChirurgie").asString() + "\"}");
        }
    }

    @Étantdonné("l'indicateur d'ISO du jeu créé par la pilote sur les cas confirmés, rapporté aux interventions")
    public void lIndicateurIso() {
        JsonNode indicateur = JEU.noeud("/indicateur");
        monde.retenir("indicateur", communes.creer(profils.jeton("pilote"), "/api/v1/analytique/indicateurs", "{\"code\": \""
                + indicateur.get("code").asString() + "\", \"libelles\": {\"fr-CA\": \"" + indicateur.get("libelle").asString()
                + "\"}, \"formule\": {\"programmeId\": \"" + monde.identifiant("programme SARM") + "\", \"etats\": [\"" + monde.identifiant("état confirmé")
                + "\"], \"denominateur\": \"EXPOSITION\", \"typeExpositionId\": \"" + monde.identifiant("type intervention")
                + "\", \"multiplicateur\": " + indicateur.get("multiplicateur").asInt() + "}}"));
    }

    private static void verifier(Monde.Reponse reponse) {
        assertThat(reponse.statut()).as(reponse.corps()).isBetween(200, 204);
    }
}
