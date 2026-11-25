package ca.vinaitsolution.pci.bdd.etapes;

import ca.vinaitsolution.pci.bdd.socle.Api;
import ca.vinaitsolution.pci.bdd.socle.ContexteBdd;
import ca.vinaitsolution.pci.bdd.socle.JeuDeDonnees;
import ca.vinaitsolution.pci.bdd.socle.Monde;
import ca.vinaitsolution.pci.bdd.socle.Profils;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;

/** Décès du patient et rapport de mortalité (ST-22 ; grille A.4.6, A.4.8 ; ADR 0034). Jeu : {@code mortalite.json}. */
public class EtapesMortalite {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("mortalite");
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;

    public EtapesMortalite(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("le décès du patient du jeu déclaré par la conseillère à Hull")
    public void leDecesDeclare() {
        communes.creer(profils.jeton("conseillère PCI"), chemin(), corps());
    }

    @Quand("la conseillère déclare de nouveau le décès du patient du jeu")
    public void laConseillereDeclareDeNouveau() {
        api.envoyer(profils.jeton("conseillère PCI"), chemin(), corps());
    }

    private String chemin() {
        String patient = ContexteBdd.base().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", monde.locataire()).query(String.class).single();
        return "/api/v1/patients/" + patient + "/deces";
    }

    private String corps() {
        return "{\"installationId\": \"" + monde.identifiant("installation HULL") + "\", \"date\": \"" + JEU.texte("/deces/date")
                + "\", \"cause\": \"" + JEU.texte("/deces/cause") + "\", \"imputabilite\": \"" + JEU.texte("/deces/imputabilite") + "\"}";
    }
}
