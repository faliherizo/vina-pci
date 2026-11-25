package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import io.cucumber.java.fr.Étantdonné;

import static org.assertj.core.api.Assertions.assertThat;

/** Alerte sur complication (ST-23 ; grille A.4.12) : destinataire et formulaire désignés par la pilote. Jeu : {@code alerte-complication.json}. */
public class EtapesAlerteComplication {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("alerte-complication");
    private final Monde monde;
    private final Api api;
    private final Profils profils;

    public EtapesAlerteComplication(Monde monde, Api api, Profils profils) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
    }

    @Étantdonné("le destinataire du jeu désigné par la pilote pour les complications")
    public void leDestinataireDesigne() {
        envoyer("/api/v1/notifications/destinataires", "{\"destinataires\": {\"COMPLICATION\": [\"" + JEU.texte("/destinataire") + "\"]}}");
    }

    @Étantdonné("le formulaire « complication DACD » désigné par la pilote pour l'alerte")
    public void leFormulaireDesigne() {
        envoyer("/api/v1/evenements/alertes", "{\"formulaires\": [\"" + monde.identifiant("formulaire") + "\"]}");
    }

    private void envoyer(String chemin, String corps) {
        Monde.Reponse reponse = api.envoyer(profils.jeton("pilote"), chemin, corps);
        assertThat(reponse.statut()).as(reponse.corps()).isEqualTo(204);
    }
}
