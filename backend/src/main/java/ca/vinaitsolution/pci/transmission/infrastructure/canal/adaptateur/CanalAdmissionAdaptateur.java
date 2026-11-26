package ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.MessagesHl7;
import ca.vinaitsolution.pci.transmission.domaine.valeur.Charge;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesAdmission;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.util.Optional;
import java.util.UUID;

/**
 * Canal du système d'admission provisoire (ST-28, A.4.3, ADR 0038) : un message HL7 v2 {@code ADT^A08} par mouvement de portage (MSH,
 * PID avec dossier de l'installation, date de naissance et sexe, OBX « PORTEUR » : agent, statut {@code F} au début et {@code D} à la
 * fin, date), accusé {@code MSA} synchrone. Sans adresse (Q-81), la destination reste non configurée. Une charge d'une autre nature est
 * refusée. Ni le message ni le jeton ne sont journalisés.
 */
@Component
public class CanalAdmissionAdaptateur implements CanalTransmission {

    private static final int LONGUEUR_CONTROLE = 20;

    private final ProprietesAdmission proprietes;
    private final HttpClient client;

    public CanalAdmissionAdaptateur(ProprietesAdmission proprietes) {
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
        if (!(charge instanceof ChargePortage portage)) {
            return new Resultat(Issue.REFUSEE, Optional.of(CanalSiSpinAdaptateur.CHARGE_INATTENDUE));
        }
        return MessagesHl7.envoyer(client, requete(adresse.get(), portage, patient), "admission");
    }

    private HttpRequest requete(URI adresse, ChargePortage charge, PatientTransmis patient) {
        HttpRequest.Builder requete = HttpRequest.newBuilder(adresse).timeout(proprietes.delai())
                .header("Content-Type", MessagesHl7.TYPE_CONTENU)
                .header("Idempotency-Key", charge.portage() + "/" + charge.mouvement())
                .POST(HttpRequest.BodyPublishers.ofString(message(charge, patient)));
        proprietes.jetonPorteur().ifPresent(jeton -> requete.header("Authorization", "Bearer " + jeton));
        return requete.build();
    }

    /** Message HL7 v2 provisoire : segments séparés par un retour de chariot, valeurs échappées. */
    String message(ChargePortage charge, PatientTransmis patient) {
        String installation = charge.installation().map(UUID::toString).orElse("");
        String statut = charge.mouvement() == ChargePortage.Mouvement.DEBUT ? "F" : "D";
        return String.join(MessagesHl7.SEGMENT,
                "MSH|^~\\&|PCI|PCI|ADMISSION|" + installation + "|" + MessagesHl7.MOMENT.format(charge.survenuLe()) + "||"
                        + proprietes.typeMessage() + "|" + controle(charge) + "|P|" + proprietes.version(),
                "EVN|A08|" + MessagesHl7.MOMENT.format(charge.survenuLe()),
                "PID|1||" + MessagesHl7.echapper(patient.dossier()) + "^^^" + installation + "^MR||||"
                        + MessagesHl7.JOUR.format(patient.dateNaissance()) + "|" + MessagesHl7.echapper(patient.sexe()),
                "OBX|1|CWE|PORTEUR||" + charge.agent() + "||||||" + statut + "|||" + MessagesHl7.JOUR.format(charge.date()))
                + MessagesHl7.SEGMENT;
    }

    /** MSH-10 (20 caractères) : moment du signalement en millisecondes et début de l'identifiant du portage, stable pour un mouvement. */
    private static String controle(ChargePortage charge) {
        String controle = charge.survenuLe().toEpochMilli() + charge.portage().toString().replace("-", "");
        return controle.substring(0, LONGUEUR_CONTROLE);
    }
}
