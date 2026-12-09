package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Gestion des éclosions (EF-005, EF-021) : signal de regroupement, ouverture, rattachement justifié, clôture. Jeu : {@code eclosions.json}. */
public class EtapesEclosions {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("eclosions");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String ECLOSIONS = "/api/v1/eclosions";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;
    private int cas;

    public EtapesEclosions(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("les catalogues et la règle de signal des éclosions paramétrés par la pilote")
    public void lesParametresDesEclosions() {
        String programmes = catalogue("programme", List.of(JEU.texte("/programme")), "programme");
        assertThat(api.envoyer(pilote(), "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}").statut())
                .isBetween(200, 204);
        String categories = catalogue("categorie-eclosion", texte("/categories"), "catégorie");
        String mesures = catalogue("mesure-eclosion", texte("/mesures"), "mesure");
        assertThat(api.envoyer(pilote(), ECLOSIONS + "/parametres/catalogues", "{\"catalogueCategoriesId\": \"" + categories
                + "\", \"catalogueMesuresId\": \"" + mesures + "\", \"catalogueProgrammesId\": \"" + programmes + "\"}").statut()).isEqualTo(204);
        assertThat(api.envoyer(pilote(), ECLOSIONS + "/parametres/signaux", "{\"regles\": [{\"programmeId\": \"" + monde.identifiant("programme "
                + JEU.texte("/programme")) + "\", \"seuil\": " + JEU.texte("/regle/seuil") + ", \"fenetreJours\": " + JEU.texte("/regle/fenetreJours")
                + "}]}").statut()).isEqualTo(204);
    }

    private List<String> texte(String pointeur) {
        return JEU.noeud(pointeur).valueStream().map(noeud -> noeud.asString()).toList();
    }

    private String catalogue(String code, List<String> valeurs, String genre) {
        String id = communes.creer(pilote(), CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}");
        valeurs.forEach(valeur -> monde.retenir(genre + " " + valeur, communes.creer(pilote(), CATALOGUES + "/" + id + "/valeurs", "{\"code\": \""
                + valeur + "\", \"libelles\": {\"fr-CA\": \"" + valeur + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}")));
        return id;
    }

    @Étantdonné("un patient hospitalisé à Hull et {int} cas de gastroentérite déclarés à Hull ces deux derniers jours")
    public void desCasDeclares(int nombre) {
        api.envoyerTexte(profils.jeton("moteur d'interface"), "/api/v1/integration/connecteurs/CLINIBASE-HULL/messages",
                Hl7Fabrique.adt("A01", "ADT-" + monde.locataire()).texte("202601010800"));
        monde.retenir("patient", ContexteBdd.base().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", monde.locataire()).query(String.class).single());
        for (int rang = 0; rang < nombre; rang++) {
            monde.retenir("cas " + (++cas), communes.creer(profils.jeton("conseillère PCI"), "/api/v1/surveillance/cas", "{\"patientId\": "
                    + "\"${patient}\", \"programmeId\": \"" + monde.identifiant("programme " + JEU.texte("/programme")) + "\", \"installationId\": "
                    + "\"${installation HULL}\", \"debut\": \"" + JourPlateforme.aujourdhui().minusDays(rang % 2) + "\"}"));
        }
    }

    @Quand("la conseillère consulte les signaux de regroupement")
    public void consulterLesSignaux() {
        api.lire(conseillere(), ECLOSIONS + "/signaux");
    }

    @Alors("un signal propose une investigation à Hull pour {int} cas, sans créer d'éclosion")
    public void unSignal(int nombre) {
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<Object>>read(corps, "$")).hasSize(1);
        assertThat(JsonPath.<String>read(corps, "$[0].installationId")).isEqualTo(monde.identifiant("installation HULL"));
        assertThat(JsonPath.<List<Object>>read(corps, "$[0].cas")).hasSize(nombre);
        api.lire(conseillere(), ECLOSIONS);
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.total")).isZero();
    }

    @Alors("aucun signal n'est proposé")
    public void aucunSignal() {
        assertThat(JsonPath.<List<Object>>read(monde.derniere().corps(), "$")).isEmpty();
    }

    @Étantdonné("la conseillère ouvre l'éclosion du jeu, de catégorie {texte}, à Hull, avec la mesure {texte}")
    public void ouvrirLEclosion(String categorie, String mesure) {
        monde.retenir("éclosion", communes.creer(conseillere(), ECLOSIONS, "{\"numero\": \"" + JEU.texte("/eclosion/numero") + "\", \"categorieId\": \""
                + monde.identifiant("catégorie " + categorie) + "\", \"debut\": \"" + JourPlateforme.aujourdhui().minusDays(JEU.noeud("/eclosion/debutIlYA").asInt())
                + "\", \"lieux\": [\"${installation HULL}\"], \"mesures\": [\"" + monde.identifiant("mesure " + mesure) + "\"]}"));
    }

    @Quand("la conseillère rattache le cas {int} à l'éclosion avec la justification du jeu")
    public void rattacher(int rang) {
        api.envoyer(conseillere(), ECLOSIONS + "/${éclosion}/cas", "{\"casId\": \"" + monde.identifiant("cas " + rang) + "\", \"justification\": \""
                + JEU.texte("/justification") + "\"}");
    }

    @Alors("l'éclosion présente le cas {int}, sa justification et son autrice")
    public void lEclosionPresenteLeCas(int rang) {
        api.lire(conseillere(), ECLOSIONS + "/${éclosion}");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<String>>read(corps, "$.cas[*].casId")).contains(monde.identifiant("cas " + rang));
        assertThat(JsonPath.<List<String>>read(corps, "$.cas[*].justification")).contains(JEU.texte("/justification"));
        assertThat(JsonPath.<List<String>>read(corps, "$.cas[*].rattachePar")).doesNotContainNull();
    }

    @Quand("la conseillère clôt l'éclosion {int} jours avant aujourd'hui")
    public void cloreAvant(int jours) {
        api.envoyer(conseillere(), ECLOSIONS + "/${éclosion}/cloture", "{\"fin\": \"" + JourPlateforme.aujourdhui().minusDays(jours) + "\"}");
    }

    @Quand("la conseillère clôt l'éclosion aujourd'hui")
    public void cloreAujourdhui() {
        cloreAvant(0);
    }

    @Et("la catégorie de l'éclosion est {texte}")
    public void laCategorie(String categorie) {
        api.lire(conseillere(), ECLOSIONS + "/${éclosion}");
        assertThat(JsonPath.<String>read(monde.derniere().corps(), "$.eclosion.categorieId")).isEqualTo(monde.identifiant("catégorie " + categorie));
    }

    private String pilote() {
        return profils.jeton("pilote");
    }

    private String conseillere() {
        return profils.jeton("conseillère PCI");
    }
}
