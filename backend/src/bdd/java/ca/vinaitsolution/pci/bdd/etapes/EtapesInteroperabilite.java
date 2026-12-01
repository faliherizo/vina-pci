package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.doublure.Hl7Fabrique;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Interopérabilité HL7 v2 : réception en temps réel, rapprochement, exceptions, doublons, connecteurs, lots de migration, transmission
 * SI-SPIN. Jeu : {@code interoperabilite.json}.
 */
public class EtapesInteroperabilite {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("interoperabilite");
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;
    @Autowired
    private DistribuerTransmissionsGestionnaire distribution;
    @Autowired
    private TransactionTemplate transaction;

    public EtapesInteroperabilite(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Quand("le système d'admission transmet l'admission {texte} du patient à l'urgence de Hull")
    public void transmettreAdmission(String controle) {
        recevoir("CLINIBASE-HULL", Hl7Fabrique.adt("A01", controle).texte());
    }

    @Quand("le système d'admission transmet le transfert {texte} du même patient en médecine")
    public void transmettreTransfert(String controle) {
        recevoir("CLINIBASE-HULL", Hl7Fabrique.adt("A02", controle).unite("MED").texte("202611040900"));
    }

    @Quand("le système d'admission transmet l'admission {texte} vers une unité inconnue du tenant")
    public void transmettreUniteInconnue(String controle) {
        recevoir("CLINIBASE-HULL", Hl7Fabrique.adt("A01", controle).unite(JEU.texte("/uniteInconnue")).texte());
    }

    @Quand("le système {texte} transmet l'admission {texte} par son connecteur")
    public void transmettrePar(String connecteur, String controle) {
        recevoir(connecteur, Hl7Fabrique.adt("A01", controle).texte());
    }

    private void recevoir(String connecteur, String message) {
        api.envoyerTexte(profils.jeton("moteur d'interface"), "/api/v1/integration/connecteurs/" + connecteur + "/messages", message);
    }

    @Alors("le message est traité à sa réception, sans doublon")
    public void leMessageEstTraite() {
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(JsonPath.<String>read(monde.derniere().corps(), "$.statut")).isEqualTo("TRAITE");
        assertThat(JsonPath.<Boolean>read(monde.derniere().corps(), "$.doublon")).isFalse();
    }

    @Alors("le message est reconnu comme un doublon déjà traité")
    public void leMessageEstUnDoublon() {
        assertThat(JsonPath.<Boolean>read(monde.derniere().corps(), "$.doublon")).isTrue();
    }

    @Et("le tenant compte {int} patient(s) et {int} séjour(s)")
    public void leTenantCompte(int patients, int sejours) {
        assertThat(compter("patient.patient")).isEqualTo(patients);
        assertThat(compter("parcours.sejour")).isEqualTo(sejours);
    }

    private int compter(String table) {
        return ContexteBdd.base().sql("SELECT count(*) FROM " + table + " WHERE locataire_id = :locataire").param("locataire", monde.locataire())
                .query(Integer.class).single();
    }

    @Alors("le message est mis en exception avec le motif de l'unité inconnue, sans rien enregistrer")
    public void leMessageEstEnException() {
        assertThat(JsonPath.<String>read(monde.derniere().corps(), "$.statut")).isEqualTo("EXCEPTION");
        assertThat(compter("parcours.sejour")).isZero();
    }

    @Et("la file des exceptions présente le message {texte} avec son motif, sans son contenu")
    public void laFileDesExceptions(String controle) {
        api.lire(profils.jeton("conseillère PCI"), "/api/v1/integration/exceptions");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].controle")).containsExactly(controle);
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].motif")).containsExactly(JEU.texte("/motifUniteInconnue"));
        assertThat(corps).doesNotContain("Tremblay").doesNotContain("PID|");
    }

    @Étantdonné("la pilote désactive le connecteur {texte}")
    public void desactiver(String connecteur) {
        assertThat(api.envoyer(profils.jeton("pilote"), "/api/v1/integration/connecteurs/" + monde.identifiant("connecteur " + connecteur)
                + "/desactivation", "{}").statut()).isBetween(200, 204);
    }

    @Étantdonné("la pilote crée le connecteur d'un nouveau système source")
    public void creerUnConnecteur() {
        var connecteur = JEU.noeud("/nouveauConnecteur");
        communes.creer(profils.jeton("pilote"), "/api/v1/integration/connecteurs", "{\"code\": \"" + connecteur.get("code").asString()
                + "\", \"nom\": \"" + connecteur.get("nom").asString() + "\", \"systemeSource\": \"" + connecteur.get("systemeSource").asString()
                + "\", \"installationId\": \"${installation HULL}\", \"typeDossier\": \"DOSSIER\", \"typeProvincial\": \"NAM\"}");
    }

    @Étantdonné("la pilote désigne le destinataire des messages en exception")
    public void designerLeDestinataire() {
        assertThat(api.envoyer(profils.jeton("pilote"), "/api/v1/notifications/destinataires", "{\"destinataires\": {\"MESSAGE_EN_EXCEPTION\": [\""
                + JEU.texte("/destinataireExceptions") + "\"]}}").statut()).isEqualTo(204);
    }

    @Alors("une notification est préparée pour le destinataire désigné, dans le tenant du message")
    public void uneNotificationEstPreparee() {
        api.lire(profils.jeton("pilote"), "/api/v1/notifications");
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.total")).isEqualTo(1);
        assertThat(monde.derniere().corps()).contains(JEU.texte("/destinataireExceptions"));
    }

    @Quand("la pilote charge le lot de migration du jeu par le connecteur {texte}")
    public void chargerLeLot(String connecteur) {
        String lot = String.join("\n", JEU.texte("/lot/enveloppeDebut"), Hl7Fabrique.adt("A01", JEU.texte("/lot/valide")).texte(),
                Hl7Fabrique.adt("A01", JEU.texte("/lot/rejete")).unite(JEU.texte("/uniteInconnue")).visite(JEU.texte("/lot/visiteRejetee")).texte(),
                JEU.texte("/lot/enveloppeFin"));
        api.envoyer(profils.jeton("pilote"), "/api/v1/integration/connecteurs/" + connecteur + "/lots", tools.jackson.databind.json.JsonMapper
                .builder().build().writeValueAsString(Map.of("contenu", lot)));
    }

    @Quand("la pilote charge le CSV d'admissions du jeu par le connecteur {texte}")
    public void chargerLeCsv(String connecteur) {
        tools.jackson.databind.json.JsonMapper json = tools.jackson.databind.json.JsonMapper.builder().build();
        api.envoyer(profils.jeton("pilote"), "/api/v1/integration/connecteurs/" + connecteur + "/lots", json.writeValueAsString(Map.of(
                "contenu", JEU.texte("/lotCsv/contenu"), "format", "CSV", "description", json.readValue(JEU.json("/lotCsv/description"),
                        Map.class))));
    }

    @Alors("le rapport de réconciliation compte {int} messages lus, {int} traité(s), {int} rejeté(s) et {int} doublon(s)")
    public void leRapport(int lus, int traites, int rejetes, int doublons) {
        String corps = monde.derniere().corps();
        assertThat(monde.derniere().statut()).as(corps).isEqualTo(201);
        assertThat(JsonPath.<Integer>read(corps, "$.lus")).isEqualTo(lus);
        assertThat(JsonPath.<Integer>read(corps, "$.traites")).isEqualTo(traites);
        assertThat(JsonPath.<Integer>read(corps, "$.rejetes")).isEqualTo(rejetes);
        assertThat(JsonPath.<Integer>read(corps, "$.doublons")).isEqualTo(doublons);
    }

    @Étantdonné("la pilote désigne la transmission SI-SPIN des cas confirmés du programme {texte}")
    public void designerLaTransmission(String programme) {
        assertThat(api.envoyer(profils.jeton("pilote"), "/api/v1/transmissions/designation", "{\"etatDeclencheur\": \"${état confirmé}\", "
                + "\"programmes\": [\"" + monde.identifiant("programme " + programme) + "\"]}").statut()).isEqualTo(204);
    }

    @Quand("le traitement planifié distribue les transmissions du tenant")
    public void distribuer() {
        transaction.executeWithoutResult(etat -> distribution.traiter(new DistribuerTransmissionsCommande(new LocataireId(monde.locataire()))));
    }

    @Alors("{int} transmission(s) vers SI-SPIN attend(ent) sa destination, sans tentative perdue")
    public void lesTransmissionsAttendent(int nombre) {
        api.lire(profils.jeton("pilote"), "/api/v1/transmissions");
        String corps = monde.derniere().corps();
        assertThat(JsonPath.<Integer>read(corps, "$.total")).isEqualTo(nombre);
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].destination")).containsOnly(JEU.texte("/transmission/destination"));
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].statut")).containsOnly(JEU.texte("/transmission/statut"));
        assertThat(JsonPath.<List<String>>read(corps, "$.elements[*].motif")).containsOnly(JEU.texte("/transmission/motif"));
        assertThat(JsonPath.<List<Integer>>read(corps, "$.elements[*].tentatives")).containsOnly(0);
    }
}
