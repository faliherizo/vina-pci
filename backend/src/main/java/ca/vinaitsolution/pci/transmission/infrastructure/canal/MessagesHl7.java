package ca.vinaitsolution.pci.transmission.infrastructure.canal;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Resultat;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * Éléments communs aux canaux HL7 v2 provisoires (SI-SPIN, ADR 0022 ; admission, ADR 0038) : formats de date, échappement, envoi
 * HTTP et lecture de l'accusé {@code MSA} synchrone. Ni le message ni la réponse ne sont journalisés.
 */
public final class MessagesHl7 {

    public static final String TYPE_CONTENU = "x-application/hl7-v2+er7";
    public static final String SEGMENT = "\r";
    private static final int LONGUEUR_MOTIF = 200;
    public static final DateTimeFormatter MOMENT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);
    public static final DateTimeFormatter JOUR = DateTimeFormatter.BASIC_ISO_DATE;
    private static final Resultat INDISPONIBLE = new Resultat(Issue.INDISPONIBLE, Optional.empty());
    private static final int ERREUR_CLIENT = 400;
    private static final int ERREUR_SERVEUR = 500;
    private static final Set<String> ACCEPTES = Set.of("AA", "CA");
    private static final Set<String> REFUSES = Set.of("AE", "AR", "CE", "CR");

    private MessagesHl7() {
    }

    /** Envoie la requête et lit l'accusé ; réseau en échec ou interruption : indisponible. */
    public static Resultat envoyer(HttpClient client, HttpRequest requete, String prefixeMotif) {
        try {
            HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());
            return accuse(reponse.statusCode(), reponse.body(), prefixeMotif);
        } catch (IOException erreur) {
            return INDISPONIBLE;
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            return INDISPONIBLE;
        }
    }

    /** Échappement HL7 des séparateurs (\E\ d'abord, pour ne pas échapper deux fois). */
    public static String echapper(String valeur) {
        return valeur.replace("\\", "\\E\\").replace("|", "\\F\\").replace("^", "\\S\\").replace("~", "\\R\\").replace("&", "\\T\\");
    }

    /** Accusé : 5xx → indisponible ; MSA AA/CA → acceptée ; AE/AR/CE/CR ou 4xx → refusée avec motif ; sinon indisponible. */
    private static Resultat accuse(int statut, String corps, String prefixeMotif) {
        if (statut >= ERREUR_SERVEUR) {
            return INDISPONIBLE;
        }
        Optional<String[]> msa = msa(corps);
        String code = msa.filter(champs -> champs.length > 1).map(champs -> champs[1]).orElse("");
        if (statut < ERREUR_CLIENT && ACCEPTES.contains(code)) {
            return new Resultat(Issue.ACCEPTEE, Optional.empty());
        }
        if (statut >= ERREUR_CLIENT || REFUSES.contains(code)) {
            return new Resultat(Issue.REFUSEE, Optional.of(motif(statut, msa, prefixeMotif)));
        }
        return INDISPONIBLE;
    }

    private static Optional<String[]> msa(String corps) {
        return Arrays.stream(Optional.ofNullable(corps).orElse("").split("[\r\n]+")).filter(segment -> segment.startsWith("MSA|"))
                .findFirst().map(segment -> segment.split("\\|", -1));
    }

    private static String motif(int statut, Optional<String[]> msa, String prefixeMotif) {
        String motif = msa.filter(champs -> champs.length > 3).map(champs -> champs[3]).filter(texte -> !texte.isBlank())
                .orElse(prefixeMotif + ".http-" + statut);
        return motif.length() <= LONGUEUR_MOTIF ? motif : motif.substring(0, LONGUEUR_MOTIF);
    }
}
