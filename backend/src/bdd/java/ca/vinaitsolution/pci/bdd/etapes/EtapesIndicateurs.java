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

/**
 * Indicateurs, taux, courbes, ventilations et exports (grille A.1.5, A.1.7, A.1.8, A.4, A.7 ; B.1.2, B.2). Jeu : {@code indicateurs.json}.
 */
public class EtapesIndicateurs {

    private static final JeuDeDonnees JEU = JeuDeDonnees.charger("indicateurs");
    private static final String CATALOGUES = "/api/v1/referentiels/catalogues";
    private static final String INDICATEURS = "/api/v1/analytique/indicateurs";
    private final Monde monde;
    private final Api api;
    private final Profils profils;
    private final EtapesCommunes communes;

    public EtapesIndicateurs(Monde monde, Api api, Profils profils, EtapesCommunes communes) {
        this.monde = monde;
        this.api = api;
        this.profils = profils;
        this.communes = communes;
    }

    @Étantdonné("les programmes et le workflow des cas paramétrés par la pilote")
    public void lesProgrammesEtLeWorkflow() {
        String programmes = catalogue("programme");
        JEU.noeud("/programmes").forEach(code -> monde.retenir("programme " + code.asString(), valeur(programmes, code.asString())));
        verifier(api.envoyer(pilote(), "/api/v1/surveillance/parametres", "{\"catalogueProgrammesId\": \"" + programmes + "\"}"));
        String etats = catalogue("etat-cas");
        String initial = valeur(etats, JEU.texte("/etats/initial"));
        monde.retenir("état confirmé", valeur(etats, JEU.texte("/etats/confirme")));
        String motifs = catalogue("motif-decision");
        monde.retenir("motif", valeur(motifs, JEU.texte("/motif")));
        verifier(api.envoyer(pilote(), "/api/v1/surveillance/parametres/workflow/catalogues", "{\"catalogueEtatsId\": \"" + etats
                + "\", \"catalogueMotifsId\": \"" + motifs + "\"}"));
        verifier(api.envoyer(pilote(), "/api/v1/surveillance/parametres/workflow/regles", "{\"etatInitialId\": \"" + initial
                + "\", \"transitions\": [{\"departId\": \"" + initial + "\", \"arriveeId\": \"" + monde.identifiant("état confirmé") + "\"}]}"));
    }

    @Étantdonné("le patient admis à Hull et les cas du jeu déclarés, puis confirmés par la conseillère")
    public void lesCasDeclaresEtConfirmes() {
        api.envoyerTexte(profils.jeton("moteur d'interface"), "/api/v1/integration/connecteurs/CLINIBASE-HULL/messages",
                avecMedecinTraitant(Hl7Fabrique.adt("A01", "ADT-" + monde.locataire()).texte(JEU.texte("/admission"))));
        assertThat(monde.derniere().corps()).contains("\"TRAITE\"");
        String patient = ContexteBdd.base().sql("SELECT id::text FROM patient.patient WHERE locataire_id = :locataire")
                .param("locataire", monde.locataire()).query(String.class).single();
        for (JsonNode cas : JEU.noeud("/cas")) {
            String id = communes.creer(conseillere(), "/api/v1/surveillance/cas", "{\"patientId\": \"" + patient + "\", \"programmeId\": \""
                    + monde.identifiant("programme " + cas.get("programme").asString()) + "\", \"installationId\": \""
                    + monde.identifiant("installation " + cas.get("installation").asString()) + "\", \"debut\": \"" + cas.get("debut").asString() + "\"}");
            if (cas.get("confirme").asBoolean()) {
                verifier(api.envoyer(conseillere(), "/api/v1/surveillance/cas/" + id + "/decisions", "{\"version\": 0, \"etatId\": \""
                        + monde.identifiant("état confirmé") + "\", \"motifId\": \"" + monde.identifiant("motif") + "\"}"));
            }
        }
    }

    /** Médecin traitant (PV1-7) et spécialité (PV1-10) du séjour, tels que les transmet le système d'admission (ST-16 a). */
    private static String avecMedecinTraitant(String message) {
        List<String> segments = new java.util.ArrayList<>(List.of(message.split("\r")));
        for (int rang = 0; rang < segments.size(); rang++) {
            if (segments.get(rang).startsWith("PV1|")) {
                String[] champs = segments.get(rang).split("\\|", -1);
                champs[7] = JEU.texte("/medecin/code") + "^" + JEU.texte("/medecin/nom") + "^" + JEU.texte("/medecin/prenom");
                champs[10] = JEU.texte("/specialite");
                segments.set(rang, String.join("|", champs));
            }
        }
        return String.join("\r", segments);
    }

    @Étantdonné("l'indicateur du jeu créé par la pilote sur les cas confirmés")
    public void lIndicateurCree() {
        JsonNode indicateur = JEU.noeud("/indicateur");
        monde.retenir("indicateur", communes.creer(pilote(), INDICATEURS, "{\"code\": \"" + indicateur.get("code").asString()
                + "\", \"libelles\": {\"fr-CA\": \"" + indicateur.get("libelle").asString() + "\"}, \"formule\": "
                + formule("[\"" + monde.identifiant("état confirmé") + "\"]", indicateur.get("multiplicateur").asInt()) + "}"));
    }

    private String formule(String etats, int multiplicateur) {
        return "{\"programmeId\": \"" + monde.identifiant("programme " + JEU.texte("/indicateur/programme")) + "\", \"etats\": " + etats
                + ", \"denominateur\": \"" + JEU.texte("/indicateur/denominateur") + "\", \"multiplicateur\": " + multiplicateur + "}";
    }

    @Quand("{texte} consulte le résultat de l'indicateur pour Hull sur la période du jeu")
    public void consulterLeResultat(String profil) {
        api.lire(profils.jeton(profil), INDICATEURS + "/${indicateur}/resultat?installationId=${installation HULL}" + periode());
    }

    @Quand("la pilote révise l'indicateur pour compter tous les cas, par {int} patients-jours")
    public void laPiloteReviseLIndicateur(int multiplicateur) {
        verifier(api.envoyer(pilote(), INDICATEURS + "/${indicateur}/revision", formule("[]", multiplicateur)));
    }

    @Alors("le résultat compte {int} cas pour {int} patients-jours, soit {texte}, dans la version {int} de l'indicateur")
    public void leResultat(int numerateur, int denominateur, String valeur, int version) {
        String corps = monde.derniere().corps();
        assertThat(monde.derniere().statut()).as(corps).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(corps, "$.numerateur")).isEqualTo(numerateur);
        assertThat(JsonPath.<Integer>read(corps, "$.denominateur")).isEqualTo(denominateur);
        assertThat(String.valueOf((Object) JsonPath.read(corps, "$.valeur"))).isEqualTo(valeur);
        assertThat(JsonPath.<Integer>read(corps, "$.indicateur.version")).isEqualTo(version);
    }

    @Quand("{texte} trace la courbe hebdomadaire du programme {texte} sur la période du jeu")
    public void tracerLaCourbe(String profil, String programme) {
        api.lire(profils.jeton(profil), "/api/v1/analytique/courbe?programmeId=" + monde.identifiant("programme " + programme) + periode()
                + "&granularite=SEMAINE");
        monde.retenir("courbe " + programme, monde.derniere().corps());
    }

    @Alors("la courbe du programme {texte} compte {int} semaines et {int} cas")
    public void laCourbeCompte(String programme, int semaines, int cas) {
        String courbe = monde.identifiant("courbe " + programme);
        assertThat(JsonPath.<List<Object>>read(courbe, "$.points")).hasSize(semaines);
        assertThat(JsonPath.<List<Integer>>read(courbe, "$.points[*].cas").stream().mapToInt(Integer::intValue).sum()).isEqualTo(cas);
    }

    @Et("les courbes des programmes {texte} et {texte} portent sur les mêmes semaines")
    public void lesCourbesSontComparables(String premier, String second) {
        assertThat(JsonPath.<List<String>>read(monde.identifiant("courbe " + premier), "$.points[*].debut"))
                .isEqualTo(JsonPath.<List<String>>read(monde.identifiant("courbe " + second), "$.points[*].debut"));
    }

    @Et("la ventilation de la courbe {texte} compte {int} cas à {texte}")
    public void laVentilationParInstallation(String programme, int nombre, String installation) {
        assertThat(cas(monde.identifiant("courbe " + programme), installation)).isEqualTo(nombre);
    }

    private int cas(String courbe, String installation) {
        return JsonPath.<List<Integer>>read(courbe, "$.ventilation[?(@.installationId == '" + monde.identifiant("installation " + installation)
                + "')].cas").stream().mapToInt(Integer::intValue).sum();
    }

    @Quand("{texte} ventile le résultat de l'indicateur par {texte}")
    public void ventiler(String profil, String axe) {
        api.lire(profils.jeton(profil), INDICATEURS + "/${indicateur}/resultat/ventilation?installationId=${installation HULL}" + periode()
                + "&axe=" + axe);
    }

    @Alors("la ventilation compte {int} ligne(s) dont la première totalise {int} cas")
    public void laVentilationCompte(int lignes, int numerateur) {
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(monde.derniere().corps(), "$.lignes")).hasSize(lignes);
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.lignes[0].numerateur")).isEqualTo(numerateur);
    }

    @Alors("la ventilation ne compte aucune ligne et {int} cas non attribués")
    public void laVentilationNeCompteAucuneLigne(int nonAttribues) {
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(monde.derniere().corps(), "$.lignes")).isEmpty();
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.nonAttribues")).isEqualTo(nonAttribues);
    }

    @Étantdonné("l'exercice financier du jeu enregistré par la pilote")
    public void lExerciceFinancier() {
        api.envoyer(pilote(), "/api/v1/analytique/exercices", JEU.json("/exercice"));
        verifier(monde.derniere());
        monde.retenir("exercice", JsonPath.read(monde.derniere().corps(), "$.id"));
    }

    @Quand("{texte} ventile le résultat de l'indicateur par période financière de l'exercice")
    public void ventilerParPeriodeFinanciere(String profil) {
        api.lire(profils.jeton(profil), INDICATEURS + "/${indicateur}/resultat/ventilation?installationId=${installation HULL}"
                + "&axe=PERIODE_FINANCIERE&exerciceId=${exercice}");
    }

    @Quand("{texte} croise la ventilation de l'indicateur par {texte} avec les périodes de l'exercice")
    public void croiserAvecLesPeriodes(String profil, String axe) {
        api.lire(profils.jeton(profil), INDICATEURS + "/${indicateur}/resultat/ventilation/periodes?installationId=${installation HULL}"
                + "&axe=" + axe + "&exerciceId=${exercice}");
    }

    @Alors("le croisement compte {int} périodes, {int} cas sur l'exercice dont {int} en première période")
    public void leCroisementCompte(int periodes, int casExercice, int casPremierePeriode) {
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(JsonPath.<List<Object>>read(monde.derniere().corps(), "$.periodes")).hasSize(periodes);
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.exercice.global.numerateur")).isEqualTo(casExercice);
        assertThat(JsonPath.<Integer>read(monde.derniere().corps(), "$.periodes[0].ventilation.global.numerateur"))
                .isEqualTo(casPremierePeriode);
    }

    @Quand("{texte} exporte la liste des cas du programme {texte} au format {texte}")
    public void exporter(String profil, String programme, String format) {
        api.envoyer(profils.jeton(profil), "/api/v1/analytique/exports/cas", exportCas(programme, format, false, ""));
    }

    @Quand("{texte} exporte la liste nominative des cas du programme {texte} au format {texte} sans motif")
    public void exporterNominatifSansMotif(String profil, String programme, String format) {
        api.envoyer(profils.jeton(profil), "/api/v1/analytique/exports/cas", exportCas(programme, format, true, ""));
    }

    @Quand("{texte} exporte la liste nominative des cas du programme {texte} au format {texte} avec le motif du jeu")
    public void exporterNominatifMotive(String profil, String programme, String format) {
        api.envoyer(profils.jeton(profil), "/api/v1/analytique/exports/cas", exportCas(programme, format, true,
                JEU.texte("/motifExportNominatif")));
    }

    private String exportCas(String programme, String format, boolean nominatif, String motif) {
        return "{\"programmeId\": \"" + monde.identifiant("programme " + programme) + "\", \"debut\": \"" + JEU.texte("/periode/debut")
                + "\", \"fin\": \"" + JEU.texte("/periode/fin") + "\", \"format\": \"" + format + "\", \"nominatif\": " + nominatif
                + ", \"motif\": \"" + motif + "\"}";
    }

    @Alors("le fichier exporté est du type attendu pour le format {texte}, nommé d'après la période")
    public void leFichierEstDuTypeAttendu(String format) {
        Monde.Reponse reponse = monde.derniere();
        assertThat(reponse.statut()).as(reponse.corps()).isEqualTo(200);
        assertThat(reponse.typeContenu()).startsWith(JEU.texte("/formats/" + format + "/type"));
        assertThat(reponse.disposition()).contains(JEU.texte("/periode/debut") + "_" + JEU.texte("/periode/fin") + "."
                + JEU.texte("/formats/" + format + "/extension"));
    }

    @Alors("le fichier est dé-identifié : des pseudonymes, aucun nom de patient")
    public void leFichierEstDeIdentifie() {
        assertThat(monde.derniere().corps()).contains("P-").doesNotContain("Tremblay");
    }

    @Alors("le fichier nomme les patients")
    public void leFichierNommeLesPatients() {
        assertThat(monde.derniere().statut()).as(monde.derniere().corps()).isEqualTo(200);
        assertThat(monde.derniere().corps()).contains("Tremblay");
    }

    private String periode() {
        return "&debut=" + JEU.texte("/periode/debut") + "&fin=" + JEU.texte("/periode/fin");
    }

    private String catalogue(String code) {
        return communes.creer(pilote(), CATALOGUES, "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \"" + code + "\"}}");
    }

    private String valeur(String catalogue, String code) {
        return communes.creer(pilote(), CATALOGUES + "/" + catalogue + "/valeurs", "{\"code\": \"" + code + "\", \"libelles\": {\"fr-CA\": \""
                + code + "\"}, \"ordre\": 1, \"effetDu\": \"2020-01-01\"}");
    }

    private static void verifier(Monde.Reponse reponse) {
        assertThat(reponse.statut()).as(reponse.corps()).isBetween(200, 204);
    }

    private String pilote() {
        return profils.jeton("pilote");
    }

    private String conseillere() {
        return profils.jeton("conseillère PCI");
    }
}
