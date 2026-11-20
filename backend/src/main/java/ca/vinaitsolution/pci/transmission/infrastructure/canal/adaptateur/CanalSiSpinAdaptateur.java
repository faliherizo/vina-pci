package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Canal SI-SPIN provisoire (ST-07 c, ADR 0022 révisé, A-10, A-15) : un message HL7 v2 par transmission (MSH, PID avec dossier, date de
 * naissance et sexe, OBR du cas, OBX programme / installation / début / état), accusé {@code MSA} synchrone. Sans adresse (Q-07), la
 * destination reste non configurée. Ni le message ni le jeton ne sont journalisés.
 */
@Component
public class CanalSiSpinAdaptateur implements CanalTransmission {

    static final String TYPE_CONTENU = "x-application/hl7-v2+er7";
    static final int LONGUEUR_MOTIF = 200;
    private static final int ERREUR_CLIENT = 400;
    private static final int ERREUR_SERVEUR = 500;
    private static final int LONGUEUR_CONTROLE = 20;
    private static final String SEGMENT = "\r";
    private static final DateTimeFormatter MOMENT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter JOUR = DateTimeFormatter.BASIC_ISO_DATE;
    private static final Set<String> ACCEPTES = Set.of("AA", "CA");
    private static final Set<String> REFUSES = Set.of("AE", "AR", "CE", "CR");
    private static final Resultat INDISPONIBLE = new Resultat(Issue.INDISPONIBLE, Optional.empty());

    private final ProprietesSiSpin proprietes;
    private final HttpClient client;

    public CanalSiSpinAdaptateur(ProprietesSiSpin proprietes) {
        this.proprietes = proprietes;
        this.client = HttpClient.newBuilder().connectTimeout(proprietes.delai()).build();
    }

    @Override
    public boolean estConfiguree(String destination) {
        return proprietes.destination().isPresent();
    }

    @Override
    public Resultat envoyer(String destination, ChargeTransmission charge, PatientTransmis patient) {
        Optional<URI> adresse = proprietes.destination();
        if (adresse.isEmpty()) {
            return new Resultat(Issue.NON_CONFIGUREE, Optional.empty());
        }
        try {
            HttpResponse<String> reponse = client.send(requete(adresse.get(), charge, patient), HttpResponse.BodyHandlers.ofString());
            return accuse(reponse.statusCode(), reponse.body());
        } catch (IOException erreur) {
            return INDISPONIBLE;
        } catch (InterruptedException erreur) {
            Thread.currentThread().interrupt();
            return INDISPONIBLE;
        }
    }

    private HttpRequest requete(URI adresse, ChargeTransmission charge, PatientTransmis patient) {
        HttpRequest.Builder requete = HttpRequest.newBuilder(adresse).timeout(proprietes.delai())
                .header("Content-Type", TYPE_CONTENU).header("Idempotency-Key", charge.cas() + "/" + charge.decideLe())
                .POST(HttpRequest.BodyPublishers.ofString(message(charge, patient)));
        proprietes.jetonPorteur().ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
        return requete.build();
    }

    /** Message HL7 v2 provisoire : segments séparés par un retour de chariot, valeurs échappées. */
    String message(ChargeTransmission charge, PatientTransmis patient) {
        String installation = charge.installation().map(UUID::toString).orElse("");
        return String.join(SEGMENT,
                "MSH|^~\\&|PCI|PCI|SI-SPIN|ESV2|" + MOMENT.format(charge.decideLe()) + "||" + proprietes.typeMessage() + "|" + controle(charge)
                        + "|P|" + proprietes.version(),
                "PID|1||" + echapper(patient.dossier()) + "^^^" + installation + "^MR||||" + JOUR.format(patient.dateNaissance()) + "|"
                        + echapper(patient.sexe()),
                "OBR|1|" + charge.cas(),
                "OBX|1|ST|PROGRAMME||" + charge.programme() + "||||||F",
                "OBX|2|ST|INSTALLATION||" + installation + "||||||F",
                "OBX|3|DT|DEBUT||" + jour(charge.debut()) + "||||||F",
                "OBX|4|ST|ETAT||" + charge.etat() + "||||||F") + SEGMENT;
    }

    /** MSH-10 (20 caractères) : moment de la décision en millisecondes et début de l'identifiant du cas, stable pour une décision. */
    private static String controle(ChargeTransmission charge) {
        String controle = charge.decideLe().toEpochMilli() + charge.cas().toString().replace("-", "");
        return controle.substring(0, LONGUEUR_CONTROLE);
    }

    private static String jour(LocalDate date) {
        return JOUR.format(date);
    }

    /** Échappement HL7 des séparateurs (\E\ d'abord, pour ne pas échapper deux fois). */
    static String echapper(String valeur) {
        return valeur.replace("\\", "\\E\\").replace("|", "\\F\\").replace("^", "\\S\\").replace("~", "\\R\\").replace("&", "\\T\\");
    }

    /** Accusé : 5xx → indisponible ; MSA AA/CA → acceptée ; AE/AR/CE/CR ou 4xx → refusée avec motif ; sinon indisponible. */
    Resultat accuse(int statut, String corps) {
        if (statut >= ERREUR_SERVEUR) {
            return INDISPONIBLE;
        }
        Optional<String[]> msa = msa(corps);
        String code = msa.filter(champs -> champs.length > 1).map(champs -> champs[1]).orElse("");
        if (statut < ERREUR_CLIENT && ACCEPTES.contains(code)) {
            return new Resultat(Issue.ACCEPTEE, Optional.empty());
        }
        if (statut >= ERREUR_CLIENT || REFUSES.contains(code)) {
            return new Resultat(Issue.REFUSEE, Optional.of(motif(statut, msa)));
        }
        return INDISPONIBLE;
    }

    private static Optional<String[]> msa(String corps) {
        return Arrays.stream(Optional.ofNullable(corps).orElse("").split("[\r\n]+")).filter(segment -> segment.startsWith("MSA|"))
                .findFirst().map(segment -> segment.split("\\|", -1));
    }

    private static String motif(int statut, Optional<String[]> msa) {
        String motif = msa.filter(champs -> champs.length > 3).map(champs -> champs[3]).filter(texte -> !texte.isBlank())
                .orElse("si-spin.http-" + statut);
        return motif.length() <= LONGUEUR_MOTIF ? motif : motif.substring(0, LONGUEUR_MOTIF);
    }
}
