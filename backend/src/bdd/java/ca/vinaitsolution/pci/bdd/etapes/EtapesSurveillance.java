package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.integration.doublure.OruFabrique;
import ca.vinaitsolution.pci.support.JourPlateforme;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Surveillance automatisée (grille A.1, A.5, A.6) : catalogues et paramètres du laboratoire, définitions rédigées par la pilote et
 * publiées par l'approbatrice, admission ADT puis résultat ORU transmis par le SIL-P. Jeu : {@code surveillance.json}.
 */
public class EtapesSurveillance {

    private static final JeuDeDonnees SURVEILLANCE = JeuDeDonnees.charger("surveillance");
    private static final DateTimeFormatter HL7 = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String DEFINITIONS = "/api/v1/surveillance/definitions";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;
    private LocalDateTime admission;
    private int messages;

    public EtapesSurveillance(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("le laboratoire et la surveillance paramétrés par la pilote")
    public void leLaboratoireEtLaSurveillanceParametres() {
        String specimens = catalogue("specimens", "spécimen");
        String organismes = catalogue("organismes", "organisme");
        String programmes = catalogue("programmes", "programme");
        api.envoyer(pilote(), "/api/v1/laboratoire/parametres", "{\"catalogueSpecimensId\": \"" + specimens + "\", \"catalogueOrganismesId\": \""
                + organismes + "\", \"codesObservationOrganisme\": " + SURVEILLANCE.json("/codesObservationOrganisme") + "}");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isBetween(200, 204);
        api.envoyer(pilote(), "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isBetween(200, 204);
    }

    /** Catalogue du jeu, ses valeurs en vigueur et leurs codes du système source ; chaque valeur est retenue « <genre> <code> ». */
    private String catalogue(String cle, String genre) {
        JsonNode catalogue = SURVEILLANCE.noeud("/catalogues/" + cle);
        String code = catalogue.get("code").asString();
        String id = communes.creer(pilote(), CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}");
        monde.retenir("catalogue " + cle, id);
        for (JsonNode valeur : catalogue.get("valeurs")) {
            ajouterValeur(id, genre, valeur.get("code").asString(), valeur.has("source") ? valeur.get("source").asString() : "");
        }
        return id;
    }

    private void ajouterValeur(String catalogue, String genre, String code, String source) {
        String valeur = communes.creer(pilote(), CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \""
                + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}");
        monde.retenir(genre + " " + code, valeur);
        if (!source.isEmpty()) {
            communes.creer(pilote(), CATALOGUES + "/" + catalogue + "/correspondances", "{\"systemeSource\": \""
                    + SURVEILLANCE.texte("/systemeSource") + "\", \"codeSource\": \"" + source + "\", \"valeurId\": \"" + valeur
                    + "\", \"effetDu\": \"2020-01-01\"}");
        }
    }

    @Étantdonné("la définition {texte} rédigée par la pilote et publiée par l'approbatrice")
    public void laDefinitionPubliee(String definition) {
        laDefinitionRedigee(definition);
        publier(definition, "approbatrice");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
    }

    @Étantdonné("la définition {texte} rédigée par la pilote")
    public void laDefinitionRedigee(String definition) {
        JsonNode jeu = SURVEILLANCE.noeud("/definitions/" + definition);
        String id = communes.creer(pilote(), DEFINITIONS, "{\"code\": \"" + definition.toLowerCase() + "-nosocomial\", \"libelles\": {\"fr-CA\": \""
                + definition + " nosocomial\"}, \"programmeId\": \"" + monde.identifiant("programme " + jeu.get("programme").asString()) + "\"}");
        monde.retenir("définition " + definition, id);
        rediger(definition, jeu.get("organisme").asString(), jeu.get("specimen").asString(), jeu.get("delaiHeures").asInt());
    }

    private void rediger(String definition, String organisme, String specimen, int delaiHeures) {
        api.envoyer(pilote(), DEFINITIONS + "/" + monde.identifiant("définition " + definition) + "/versions", "{\"criteres\": [{\"type\": "
                + "\"ORGANISME\", \"valeurs\": [\"" + monde.identifiant("organisme " + organisme) + "\"]}, {\"type\": \"SPECIMEN\", \"valeurs\": [\""
                + monde.identifiant("spécimen " + specimen) + "\"]}, {\"type\": \"DELAI_ADMISSION\", \"heures\": " + delaiHeures + "}]}");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
    }

    /** Première version en vigueur depuis 2020 ; une révision prend effet après elle, avant les prélèvements du scénario. */
    private void publier(String definition, String profil) {
        String effetDu = dejaPubliee(definition) ? JourPlateforme.aujourdhui().minusDays(10).toString() : "2020-01-01";
        api.envoyer(profils.jeton(profil), DEFINITIONS + "/" + monde.identifiant("définition " + definition) + "/publication",
                "{\"effetDu\": \"" + effetDu + "\"}");
    }

    private boolean dejaPubliee(String definition) {
        api.lire(pilote(), DEFINITIONS);
        return !JsonPath.<List<Object>>read(monde.derniere().corps(), "$[?(@.id == '" + monde.identifiant("définition " + definition)
                + "')].versions[?(@.approbateur != null)]").isEmpty();
    }

    @Étantdonné("le patient admis à l'urgence de Hull il y a {int} jours")
    public void lePatientAdmis(int jours) {
        admission = LocalDateTime.now().withSecond(0).withNano(0).minusDays(jours);
        recevoir("CLINIBASE-HULL", Hl7Fabrique.adt("A01", "ADT-" + monde.locataire()).texte(admission.format(HL7)));
    }

    @Quand("le SIL-P transmet un résultat conforme à la définition {texte} prélevé {int} heures après l'admission")
    public void leSilTransmetUnResultatConforme(String definition, int heures) {
        JsonNode jeu = SURVEILLANCE.noeud("/definitions/" + definition);
        transmettre(source("organismes", jeu.get("organisme").asString()), source("specimens", jeu.get("specimen").asString()),
                jeu.get("observation").asString() + "|" + jeu.get("type").asString(), heures);
    }

    @Quand("le SIL-P transmet un résultat d'un autre organisme que la définition {texte} prélevé {int} heures après l'admission")
    public void leSilTransmetUnResultatNonConforme(String definition, int heures) {
        JsonNode jeu = SURVEILLANCE.noeud("/definitions/" + definition);
        String autre = "ERV".equals(jeu.get("organisme").asString()) ? "SARM" : "ERV";
        transmettre(source("organismes", autre), source("specimens", jeu.get("specimen").asString()), "11475-1|CWE", heures);
    }

    /** Résultat final d'une OBR (spécimen en OBR-15) et d'une OBX (code d'observation, type de valeur, valeur source). */
    private void transmettre(String organismeSource, String specimenSource, String observation, int heures) {
        String[] codeEtType = observation.split("\\|");
        String groupe = String.join("\r", OruFabrique.obr("L-" + (++messages), "F", specimenSource, admission.plusHours(heures).format(HL7)),
                "OBX|1|" + codeEtType[1] + "|" + codeEtType[0] + "^Résultat^LN||" + organismeSource + "^Résultat^L||||||F");
        recevoir("SILP-HULL", OruFabrique.oru("ORU-" + messages + "-" + monde.locataire()).visite("V-1001").groupes(groupe).texte());
    }

    private static String source(String catalogue, String code) {
        for (JsonNode valeur : SURVEILLANCE.noeud("/catalogues/" + catalogue + "/valeurs")) {
            if (valeur.get("code").asString().equals(code)) {
                return valeur.get("source").asString();
            }
        }
        throw new IllegalStateException("Jeu « surveillance » : aucun code source pour " + catalogue + " " + code);
    }

    private void recevoir(String connecteur, String message) {
        api.envoyerTexte(profils.jeton("moteur d'interface"), "/api/v1/integration/connecteurs/" + connecteur + "/messages", message);
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(monde.derniere().corps()).as("message traité").contains("\"TRAITE\"");
    }

    @Alors("un cas candidat de la définition {texte} est créé, sans état décidé")
    public void unCasCandidatEstCree(String definition) {
        api.lire(profils.jeton("conseillère PCI"), "/api/v1/surveillance/cas");
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.total")).isEqualTo(1);
        assertThat(JsonPath.<String>read(monde.derniere().corps(), "$.elements[0].detection.definitionId"))
                .isEqualTo(monde.identifiant("définition " + definition));
        assertThat(JsonPath.<List<Object>>read(monde.derniere().corps(), "$.elements[*].etatId")).containsOnlyNulls();
    }

    @Alors("aucun cas n'est créé")
    public void aucunCasNEstCree() {
        api.lire(profils.jeton("conseillère PCI"), "/api/v1/surveillance/cas");
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.total")).isZero();
    }

    @Quand("la pilote rédige une nouvelle version de la définition {texte} avec un délai de {int} heures")
    public void laPiloteRedigeUneNouvelleVersion(String definition, int heures) {
        JsonNode jeu = SURVEILLANCE.noeud("/definitions/" + definition);
        rediger(definition, jeu.get("organisme").asString(), jeu.get("specimen").asString(), heures);
    }

    @Et("l'approbatrice publie la définition {texte}")
    public void lApprobatricePublie(String definition) {
        publier(definition, "approbatrice");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
    }

    @Quand("son autrice tente de publier elle-même la définition {texte}")
    public void sonAutriceTenteDePublier(String definition) {
        JsonNode jeu = SURVEILLANCE.noeud("/definitions/" + definition);
        api.envoyer(profils.jeton("pilote-approbatrice"), DEFINITIONS + "/" + monde.identifiant("définition " + definition) + "/versions",
                "{\"criteres\": [{\"type\": \"ORGANISME\", \"valeurs\": [\"" + monde.identifiant("organisme " + jeu.get("organisme").asString())
                        + "\"]}, {\"type\": \"DELAI_ADMISSION\", \"heures\": 24}]}");
        publier(definition, "pilote-approbatrice");
    }

    @Alors("la définition {texte} est en vigueur dans sa version {int}, approuvée par une autre personne que son autrice")
    public void laDefinitionEstEnVigueur(String definition, int version) {
        api.lire(pilote(), DEFINITIONS);
        String chemin = "$[?(@.id == '" + monde.identifiant("définition " + definition) + "')].versions[-1:]";
        assertThat(JsonPath.<List<Integer>>read(monde.derniere().corps(), chemin + ".numero")).containsExactly(version);
        assertThat(JsonPath.<List<String>>read(monde.derniere().corps(), chemin + ".approbateur")).doesNotContainNull()
                .doesNotContain(JsonPath.<List<String>>read(monde.derniere().corps(), chemin + ".auteur").toArray(String[]::new));
    }

    @Étantdonné("la pilote ajoute au catalogue des programmes un pathogène émergent et sa correspondance de laboratoire")
    public void laPiloteAjouteUnPathogeneEmergent() {
        JsonNode emergent = SURVEILLANCE.noeud("/programmeEmergent");
        ajouterValeur(monde.identifiant("catalogue programmes"), "programme", emergent.get("code").asString(), "");
        String definition = emergent.get("code").asString();
        String id = communes.creer(pilote(), DEFINITIONS, "{\"code\": \"" + definition.toLowerCase() + "\", \"libelles\": {\"fr-CA\": \""
                + definition + "\"}, \"programmeId\": \"" + monde.identifiant("programme " + definition) + "\"}");
        monde.retenir("définition " + definition, id);
        rediger(definition, emergent.get("organisme").asString(), emergent.get("specimen").asString(), 48);
        publier(definition, "approbatrice");
    }

    @Quand("le SIL-P transmet un résultat du pathogène émergent prélevé {int} heures après l'admission")
    public void leSilTransmetLeResultatEmergent(int heures) {
        JsonNode emergent = SURVEILLANCE.noeud("/programmeEmergent");
        transmettre(emergent.get("organismeSource").asString(), emergent.get("specimenSource").asString(), "11475-1|CWE", heures);
    }

    @Alors("un cas candidat du pathogène émergent est créé")
    public void unCasDuPathogeneEmergent() {
        unCasCandidatEstCree(SURVEILLANCE.texte("/programmeEmergent/code"));
    }

    private String pilote() {
        return profils.jeton("pilote");
    }
}
