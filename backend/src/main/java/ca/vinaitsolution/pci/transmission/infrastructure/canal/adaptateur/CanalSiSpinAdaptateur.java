package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.UUID;

/**
 * Canal SI-SPIN provisoire (ST-07 b, ADR 0022) : un document {@code pci-si-spin/0} par transmission, accusé synchrone. Sans adresse
 * configurée (Q-07), la destination reste non configurée. Ni le document ni le jeton ne sont journalisés.
 */
@Component
public class CanalSiSpinAdaptateur implements CanalTransmission {

    static final String FORMAT = "pci-si-spin/0";
    static final int LONGUEUR_MOTIF = 200;
    private static final int ERREUR_CLIENT = 400;
    private static final int ERREUR_SERVEUR = 500;
    private static final Resultat INDISPONIBLE = new Resultat(Issue.INDISPONIBLE, Optional.empty());

    private final ProprietesSiSpin proprietes;
    private final JsonMapper json;
    private final HttpClient client;

    public CanalSiSpinAdaptateur(ProprietesSiSpin proprietes, JsonMapper json) {
        this.proprietes = proprietes;
        this.json = json;
        this.client = HttpClient.newBuilder().connectTimeout(proprietes.delai()).build();
    }

    @Override
    public Resultat envoyer(String destination, ChargeTransmission charge) {
        Optional<URI> adresse = proprietes.destination();
        if (adresse.isEmpty()) {
            return new Resultat(Issue.NON_CONFIGUREE, Optional.empty());
        }
        try {
            HttpResponse<String> reponse = client.send(requete(adresse.get(), charge), HttpResponse.BodyHandlers.ofString());
            return accuse(reponse.statusCode(), reponse.body());
        } catch (IOException erreur) {
            return INDISPONIBLE;
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            return INDISPONIBLE;
        }
    }

    private HttpRequest requete(URI adresse, ChargeTransmission charge) {
        HttpRequest.Builder requete = HttpRequest.newBuilder(adresse).timeout(proprietes.delai())
                .header("Content-Type", "application/json").header("Idempotency-Key", charge.cas() + "/" + charge.decideLe())
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(Document.de(charge))));
        proprietes.jetonPorteur().ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
        return requete.build();
    }

    /** Accusé : 5xx → indisponible ; 2xx ACCEPTE → acceptée ; REFUSE ou 4xx → refusée avec motif ; illisible → indisponible. */
    Resultat accuse(int statut, String corps) {
        if (statut >= ERREUR_SERVEUR) {
            return INDISPONIBLE;
        }
        Optional<Accuse> accuse = lire(corps);
        if (statut < ERREUR_CLIENT && accuse.filter(Accuse::estAccepte).isPresent()) {
            return new Resultat(Issue.ACCEPTEE, Optional.empty());
        }
        if (statut >= ERREUR_CLIENT || accuse.filter(Accuse::estRefuse).isPresent()) {
            return new Resultat(Issue.REFUSEE, Optional.of(motif(statut, accuse)));
        }
        return INDISPONIBLE;
    }

    private Optional<Accuse> lire(String corps) {
        try {
            return Optional.ofNullable(json.readValue(corps, Accuse.class));
        } catch (JacksonException erreur) {
            return Optional.empty();
        }
    }

    private static String motif(int statut, Optional<Accuse> accuse) {
        String motif = accuse.map(Accuse::motif).filter(texte -> !texte.isBlank()).orElse("si-spin.http-" + statut);
        return motif.length() <= LONGUEUR_MOTIF ? motif : motif.substring(0, LONGUEUR_MOTIF);
    }

    /** Document transmis : identifiants internes et dates seulement (minimisation, règle 4). */
    public record Document(String format, UUID cas, UUID programme, UUID installation, String dateDebut, UUID etat, String decideLe) {

        static Document de(ChargeTransmission charge) {
            return new Document(FORMAT, charge.cas(), charge.programme(), charge.installation().orElse(null), charge.debut().toString(),
                    charge.etat(), charge.decideLe().toString());
        }
    }

    /** Accusé rendu par SI-SPIN. */
    public record Accuse(String statut, String motif) {

        boolean estAccepte() {
            return "ACCEPTE".equals(statut);
        }

        boolean estRefuse() {
            return "REFUSE".equals(statut);
        }
    }
}
