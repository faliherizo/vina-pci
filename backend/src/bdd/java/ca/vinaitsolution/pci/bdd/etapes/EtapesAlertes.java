package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import tools.jackson.databind.JsonNode;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Porteurs de BMR, alertes et recensement des contacts (grille A.2.1, A.4.2, A.7.6, A.7.7 ; EF-006). Jeu : {@code alertes.json}. */
public class EtapesAlertes {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("alertes");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;
    private int messages;

    public EtapesAlertes(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("les agents de BMR et les motifs de fin de portage paramétrés par la pilote")
    public void lesAgentsParametres() {
        String agents = catalogue("agent-bmr", "/agents", "agent");
        monde.retenir("catalogue agents", agents);
        String motifs = catalogue("motif-fin-portage", "/motifsFin", "motif de fin");
        assertThat(api.envoyer(pilote(), "/api/v1/alertes/parametres", "{\"catalogueAgentsId\": \"" + agents + "\", \"catalogueMotifsFinId\": \""
                + motifs + "\"}").statut()).isEqualTo(204);
    }

    private String catalogue(String code, String pointeur, String genre) {
        String id = communes.creer(pilote(), CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}");
        JEU.noeud(pointeur).forEach(valeur -> monde.retenir(genre + " " + valeur.asString(), valeur(id, valeur.asString())));
        return id;
    }

    private String valeur(String catalogue, String code) {
        return communes.creer(pilote(), CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \""
                + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}");
    }

    @Étantdonné("le patient index et son contact admis à l'urgence de Hull")
    public void lIndexEtSonContactAdmis() {
        admettre("index");
        admettre("contact");
    }

    private void admettre(String patient) {
        JsonNode jeu = JEU.noeud("/" + patient);
        recevoir(Hl7Fabrique.adt("A01", "ADT-" + (++messages)).identifiants(jeu.get("dossier").asString() + "^^^HULL^MR")
                .visite(jeu.get("visite").asString()).texte(jeu.get("admission").asString()));
        monde.retenir("patient " + patient, ContexteBdd.base().sql("SELECT patient_id::text FROM parcours.sejour WHERE "
                + "locataire_id = :locataire AND numero_visite = :visite").param("locataire", monde.locataire())
                .param("visite", jeu.get("visite").asString()).query(String.class).single());
    }

    @Étantdonné("la conseillère marque le patient index porteur de {texte}")
    public void marquerPorteur(String agent) {
        monde.retenir("portage", communes.creer(conseillere(), "/api/v1/patients/${patient index}/portages", "{\"agentId\": \""
                + monde.identifiant("agent " + agent) + "\", \"debut\": \"" + JEU.texte("/debutPortage") + "\"}"));
    }

    @Quand("le patient {texte} est transféré en médecine")
    public void transferer(String patient) {
        JsonNode jeu = JEU.noeud("/" + patient);
        recevoir(Hl7Fabrique.adt("A02", "ADT-" + (++messages)).identifiants(jeu.get("dossier").asString() + "^^^HULL^MR")
                .visite(jeu.get("visite").asString()).unite(JEU.texte("/transfert/unite")).texte(JEU.texte("/transfert/moment")));
    }

    @Et("le même transfert du patient {texte} est rejoué par le système source")
    public void rejouerLeTransfert(String patient) {
        transferer(patient);
    }

    @Alors("une seule alerte en attente concerne le patient {texte}, pour l'agent {texte}")
    public void uneSeuleAlerte(String patient, String agent) {
        api.lire(conseillere(), "/api/v1/alertes");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<Integer>read(corps, "$.total")).isEqualTo(1);
        assertThat(JsonPath.<String>read(corps, "$.elements[0].patientId")).isEqualTo(monde.identifiant("patient " + patient));
        assertThat(JsonPath.<String>read(corps, "$.elements[0].agentId")).isEqualTo(monde.identifiant("agent " + agent));
        monde.retenir("alerte", JsonPath.read(corps, "$.elements[0].id"));
    }

    @Alors("aucune alerte n'est en attente")
    public void aucuneAlerte() {
        api.lire(conseillere(), "/api/v1/alertes");
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.total")).isZero();
    }

    @Quand("la conseillère accuse réception de l'alerte")
    public void accuser() {
        assertThat(api.envoyer(conseillere(), "/api/v1/alertes/${alerte}/accuse", "{}").statut()).isEqualTo(204);
    }

    @Alors("l'historique des alertes conserve l'alerte accusée, avec son autrice")
    public void lHistoriqueConserveLAlerte() {
        api.lire(conseillere(), "/api/v1/alertes?enAttente=false");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].id")).contains(monde.identifiant("alerte"));
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[?(@.accusePar)].accusePar")).isNotEmpty();
    }

    @Quand("la conseillère lève le portage")
    public void leverLePortage() {
        assertThat(api.envoyer(conseillere(), "/api/v1/patients/${patient index}/portages/${portage}/levee", "{\"fin\": \""
                + JEU.texte("/finPortage") + "\", \"motifFinId\": \"" + monde.identifiant("motif de fin NEGATIVATION") + "\"}").statut())
                .isBetween(200, 204);
    }

    @Étantdonné("la pilote active le renvoi du statut de porteur au système d'admission")
    public void activerLeRenvoiDesPortages() {
        assertThat(api.envoyer(profils.jeton("pilote"), "/api/v1/transmissions/designation",
                "{\"programmes\": [], \"portagesVersAdmission\": true}").statut()).isEqualTo(204);
    }

    @Alors("{int} transmissions de portage vers le système d'admission sont en attente")
    public void lesTransmissionsDePortageAttendent(int nombre) {
        api.lire(profils.jeton("pilote"), "/api/v1/transmissions");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[?(@.nature == 'PORTAGE')].destination")).hasSize(nombre)
                .containsOnly("ADMISSION");
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[?(@.nature == 'PORTAGE')].statut")).containsOnly("EN_ATTENTE");
    }

    @Quand("la pilote ajoute un nouvel agent au catalogue des agents de BMR")
    public void ajouterUnAgent() {
        String agent = JEU.texte("/agentAjoute");
        monde.retenir("agent " + agent, valeur(monde.identifiant("catalogue agents"), agent));
    }

    @Quand("la conseillère recense les contacts du patient index sur la période du jeu")
    public void recenserLesContacts() {
        api.lire(conseillere(), "/api/v1/alertes/contacts?patient=${patient index}&debut=" + JEU.texte("/periodeContacts/debut") + "&fin="
                + JEU.texte("/periodeContacts/fin"));
    }

    @Alors("le contact partagé à l'urgence est trouvé, avec sa durée d'exposition, non encore suivi")
    public void leContactEstTrouve() {
        String corps = monde.derniere().corps();
        assertThat(monde.derniere().statut()).as(corps).isEqualTo(200);
        assertThat(JsonPath.<List<String>>read(corps, "$[*].patientId")).containsExactly(monde.identifiant("patient contact"));
        assertThat(JsonPath.<Integer>read(corps, "$[0].minutes")).isPositive();
        assertThat(JsonPath.<Boolean>read(corps, "$[0].estSuivi")).isFalse();
    }

    @Étantdonné("la conseillère met le contact sous suivi pour l'agent {texte}")
    public void mettreSousSuivi(String agent) {
        api.envoyer(conseillere(), "/api/v1/alertes/contacts/suivis", "{\"patients\": [\"${patient contact}\"], \"agentId\": \""
                + monde.identifiant("agent " + agent) + "\", \"debut\": \"" + JEU.texte("/debutSuivi") + "\"}");
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
    }

    private void recevoir(String message) {
        api.envoyerTexte(profils.jeton("moteur d'interface"), "/api/v1/integration/connecteurs/CLINIBASE-HULL/messages", message);
        assertThat(monde.derniere().corps()).as("message traité").contains("\"TRAITE\"");
    }

    private String pilote() {
        return profils.jeton("pilote");
    }

    private String conseillere() {
        return profils.jeton("conseillère PCI");
    }
}
