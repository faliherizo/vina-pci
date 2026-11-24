package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import tools.jackson.databind.JsonNode;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rapport des événements cliniques (ST-19 ; grille A.4.12, A.1.2.7) : formulaire de l'organisation, répartition par un champ de liste.
 * Jeu : {@code evenements.json}.
 */
public class EtapesRapportEvenements {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("evenements");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;

    public EtapesRapportEvenements(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("le formulaire « complication DACD » défini par la pilote et publié par l'approbatrice")
    public void leFormulairePublie() {
        String catalogue = communes.creer(pilote(), CATALOGUES, "{\"code\": \"" + JEU.texte("/catalogue") + "\", \"libelles\": {\"fr-CA\": \"Issue\"}}");
        JEU.noeud("/issues").forEach(issue -> monde.retenir("issue " + issue.asString(), communes.creer(pilote(), CATALOGUES + "/" + catalogue
                + "/valeurs", "{\"code\": \"" + issue.asString() + "\", \"libelles\": {\"fr-CA\": \"" + issue.asString() + "\"}, \"ordre\": 1, "
                + "\"effetDu\": \"2020-01-01\"}")));
        String formulaire = communes.creer(pilote(), "/api/v1/configuration/formulaires", "{\"code\": \"" + JEU.texte("/formulaire/code")
                + "\", \"libelles\": {\"fr-CA\": \"" + JEU.texte("/formulaire/libelle") + "\"}, \"champs\": [{\"code\": \"" + JEU.texte("/formulaire/champ")
                + "\", \"libelles\": {\"fr-CA\": \"Issue\"}, \"type\": \"LISTE\", \"estObligatoire\": true, \"catalogueId\": \"" + catalogue + "\"}]}");
        monde.retenir("formulaire", formulaire);
        Monde.Reponse publication = api.envoyer(profils.jeton("approbatrice"), "/api/v1/configuration/formulaires/" + formulaire + "/publication", "{}");
        assertThat(publication.statut()).as(publication.corps()).isEqualTo(204);
    }

    @Étantdonné("les complications du jeu saisies par la conseillère pour le patient admis à Hull")
    public void lesComplicationsSaisies() {
        String patient = ContexteBdd.base().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", monde.locataire()).query(String.class).single();
        for (JsonNode evenement : JEU.noeud("/evenements")) {
            communes.creer(profils.jeton("conseillère PCI"), "/api/v1/patients/" + patient + "/evenements", "{\"formulaireId\": \""
                    + monde.identifiant("formulaire") + "\", \"installationId\": \"" + monde.identifiant("installation HULL") + "\", \"moment\": \""
                    + evenement.get("moment").asString() + "\", \"valeurs\": {\"" + JEU.texte("/formulaire/champ") + "\": \""
                    + monde.identifiant("issue " + evenement.get("issue").asString()) + "\"}}");
        }
    }

    @Quand("{texte} produit le rapport des complications de Hull, réparti par issue, sur la période {texte} au {texte}")
    public void produitLeRapport(String profil, String debut, String fin) {
        api.lire(profils.jeton(profil), "/api/v1/evenements/rapport?formulaireId=${formulaire}&champ=" + JEU.texte("/formulaire/champ")
                + "&installationId=${installation HULL}&debut=" + debut + "&fin=" + fin);
    }

    @Alors("le rapport compte {int} événement(s)")
    public void leRapportCompte(int total) {
        String corps = monde.derniere().corps();
        assertThat(monde.derniere().statut()).as(corps).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(corps, "$.total")).isEqualTo(total);
    }

    @Alors("la répartition compte {int} événement(s) {texte} et {int} {texte}")
    public void laRepartitionCompte(int premier, String issuePremiere, int second, String issueSeconde) {
        assertThat(nombre(issuePremiere)).containsExactly(premier);
        assertThat(nombre(issueSeconde)).containsExactly(second);
    }

    private List<Integer> nombre(String issue) {
        return JsonPath.read(monde.derniere().corps(), "$.repartition[?(@.valeur == '" + monde.identifiant("issue " + issue) + "')].nombre");
    }

    @Alors("le détail ne porte aucun renseignement nominatif du patient")
    public void leDetailSansNominatif() {
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].patientId")).isNotEmpty();
        assertThat(corps).doesNotContain("\"nom\"", "\"prenom\"", "\"dateNaissance\"", "nam");
    }

    private String pilote() {
        return profils.jeton("pilote");
    }
}
