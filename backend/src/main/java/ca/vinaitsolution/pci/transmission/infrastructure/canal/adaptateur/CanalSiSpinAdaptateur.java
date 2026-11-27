package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.MessagesHl7;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.util.Optional;
import java.util.UUID;

/**
 * Canal SI-SPIN provisoire (ST-07 c, ADR 0022 révisé, A-10, A-15) : un message HL7 v2 par décision de cas (MSH, PID avec dossier, date
 * de naissance et sexe, OBR du cas, OBX programme / installation / début / état), accusé {@code MSA} synchrone. Sans adresse (Q-07), la
 * destination reste non configurée. Une charge d'une autre nature est refusée. Ni le message ni le jeton ne sont journalisés.
 */
@Component
public class CanalSiSpinAdaptateur implements CanalTransmission {

    static final String CHARGE_INATTENDUE = "transmission.charge-inattendue";
    private static final int LONGUEUR_CONTROLE = 20;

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
    public Resultat envoyer(String destination, Charge charge, PatientTransmis patient) {
        Optional<URI> adresse = proprietes.destination();
        if (adresse.isEmpty()) {
            return new Resultat(Issue.NON_CONFIGUREE, Optional.empty());
        }
        if (!(charge instanceof ChargeTransmission cas)) {
            return new Resultat(Issue.REFUSEE, Optional.of(CHARGE_INATTENDUE));
        }
        return MessagesHl7.envoyer(client, requete(adresse.get(), cas, patient), "si-spin");
    }

    private HttpRequest requete(URI adresse, ChargeTransmission charge, PatientTransmis patient) {
        HttpRequest.Builder requete = HttpRequest.newBuilder(adresse).timeout(proprietes.delai())
                .header("Content-Type", MessagesHl7.TYPE_CONTENU).header("Idempotency-Key", charge.cas() + "/" + charge.decideLe())
                .POST(HttpRequest.BodyPublishers.ofString(message(charge, patient)));
        proprietes.jetonPorteur().ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
        return requete.build();
    }

    /** Message HL7 v2 provisoire : segments séparés par un retour de chariot, valeurs échappées. */
    private String message(ChargeTransmission charge, PatientTransmis patient) {
        String installation = charge.installation().map(UUID::toString).orElse("");
        return String.join(MessagesHl7.SEGMENT,
                "MSH|^~\\&|PCI|PCI|SI-SPIN|ESV2|" + MessagesHl7.MOMENT.format(charge.decideLe()) + "||" + proprietes.typeMessage() + "|"
                        + controle(charge) + "|P|" + proprietes.version(),
                "PID|1||" + MessagesHl7.echapper(patient.dossier()) + "^^^" + installation + "^MR||||"
                        + MessagesHl7.JOUR.format(patient.dateNaissance()) + "|" + MessagesHl7.echapper(patient.sexe()),
                "OBR|1|" + charge.cas(),
                "OBX|1|ST|PROGRAMME||" + charge.programme() + "||||||F",
                "OBX|2|ST|INSTALLATION||" + installation + "||||||F",
                "OBX|3|DT|DEBUT||" + MessagesHl7.JOUR.format(charge.debut()) + "||||||F",
                "OBX|4|ST|ETAT||" + charge.etat() + "||||||F") + MessagesHl7.SEGMENT;
    }

    /** MSH-10 (20 caractères) : moment de la décision en millisecondes et début de l'identifiant du cas, stable pour une décision. */
    private static String controle(ChargeTransmission charge) {
        String controle = charge.decideLe().toEpochMilli() + charge.cas().toString().replace("-", "");
        return controle.substring(0, LONGUEUR_CONTROLE);
    }
}
