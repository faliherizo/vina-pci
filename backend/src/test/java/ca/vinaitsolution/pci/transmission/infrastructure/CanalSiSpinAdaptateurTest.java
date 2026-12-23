package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalSiSpinAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Canal SI-SPIN provisoire en HL7 v2 (ST-07 c, ADR 0022 révisé) contre un SI-SPIN simulé : message, accusés MSA, erreurs, délai. */
class CanalSiSpinAdaptateurTest {

    private static final PatientTransmis PATIENT = new PatientTransmis("D-1001", LocalDate.of(1949, 9, 23), "F");
    private static final String AA = "MSH|^~\\&|SI-SPIN|ESV2|PCI|PCI|20261112230000||ACK|1|P|2.5\rMSA|AA|1\r";

    private final ChargeTransmission charge = TransmissionFabrique.charge(UUID.randomUUID(), UUID.randomUUID());
    private final List<String> recus = new CopyOnWriteArrayList<>();
    private final List<String> autorisations = new CopyOnWriteArrayList<>();
    private HttpServer serveur;
    private int statut;
    private String reponse;
    private Duration attente = Duration.ZERO;

    @BeforeEach
    void demarrer() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/declarations", echange -> {
            recus.add(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            autorisations.add(String.valueOf(echange.getRequestHeaders().getFirst("Authorization")));
            dormir();
            byte[] corps = reponse.getBytes(StandardCharsets.UTF_8);
            echange.sendResponseHeaders(statut, corps.length);
            try (OutputStream sortie = echange.getResponseBody()) {
                sortie.write(corps);
            }
        });
        serveur.start();
    }

    @AfterEach
    void arreter() {
        serveur.stop(0);
    }

    private void dormir() {
        try {
            Thread.sleep(attente);
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
        }
    }

    private CanalSiSpinAdaptateur canal(Duration delai) {
        return new CanalSiSpinAdaptateur(new ProprietesSiSpin("http://127.0.0.1:" + serveur.getAddress().getPort() + "/declarations",
                "jeton-exploitation", delai, null, null));
    }

    private void repondre(int code, String corps) {
        statut = code;
        reponse = corps;
    }

    @Test
    void doitTransmettreUnMessageHl7AvecLesDonneesExigeesEtRecevoirLAcceptation() {
        // Arrange
        repondre(200, AA);

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.ACCEPTEE, Optional.empty()));
        assertThat(recus).singleElement().satisfies(message -> {
            assertThat(message.split("\r")).extracting(segment -> segment.substring(0, 3))
                    .containsExactly("MSH", "PID", "OBR", "OBX", "OBX", "OBX", "OBX");
            assertThat(message).contains("|ORU^R01|").contains("|P|2.5\r")
                    .contains("PID|1||D-1001^^^" + charge.installation().orElseThrow() + "^MR||||19490923|F\r")
                    .contains("OBR|1|" + charge.cas()).contains("OBX|3|DT|DEBUT||20261101");
            assertThat(message.split("\r")[0].split("\\|")[9]).hasSize(20).startsWith(String.valueOf(charge.decideLe().toEpochMilli()));
        });
        assertThat(autorisations).containsExactly("Bearer jeton-exploitation");
    }

    @Test
    void doitEchapperLesSeparateursHl7DesValeursRecues() {
        // Arrange
        repondre(200, AA);

        // Act
        canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, new PatientTransmis("A|B^C~D\\E&F", LocalDate.of(1949, 9, 23), "F"));

        // Assert
        assertThat(recus).singleElement().asString().contains("PID|1||A\\F\\B\\S\\C\\R\\D\\E\\E\\T\\F^^^");
    }

    @Test
    void doitPasserEnExceptionAvecLeTexteDeLAccuseAE() {
        // Arrange
        repondre(200, "MSH|^~\\&|SI-SPIN|ESV2|PCI|PCI|20261112230000||ACK|1|P|2.5\nMSA|AE|1|Programme non déclarable\n");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("Programme non déclarable")));
    }

    @Test
    void doitTronquerLeMotifDUnRefusAR() {
        // Arrange
        repondre(200, "MSA|AR|1|" + "x".repeat(300) + "\r");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.REFUSEE);
        assertThat(resultat.motif()).get().asString().hasSize(200);
    }

    @Test
    void doitNommerLeCodeDUnRefusSansTexte() {
        // Arrange
        repondre(200, "MSA|CR|1\r");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("si-spin.http-200")));
    }

    @Test
    void doitNommerLeStatutDUneErreurClienteSansAccuse() {
        // Arrange
        repondre(400, "requête invalide");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("si-spin.http-400")));
    }

    @Test
    void doitReessayerPlusTardSurUneErreurServeur() {
        // Arrange
        repondre(503, "");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardSansSegmentMsa() {
        // Arrange
        repondre(200, "<html>maintenance</html>");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardSurUnSegmentMsaSansCode() {
        // Arrange
        repondre(200, "MSA|\r");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardQuandSiSpinDepasseLeDelai() {
        // Arrange
        repondre(200, AA);
        attente = Duration.ofSeconds(2);

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofMillis(200)).envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardQuandSiSpinEstArrete() {
        // Arrange
        CanalSiSpinAdaptateur canal = canal(Duration.ofSeconds(1));
        serveur.stop(0);

        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitRendreLaMainSansPerdreLInterruption() {
        // Arrange
        repondre(200, AA);
        attente = Duration.ofSeconds(2);
        CanalSiSpinAdaptateur canal = canal(Duration.ofSeconds(5));
        Thread.currentThread().interrupt();

        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("SI_SPIN", charge, PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
        assertThat(Thread.interrupted()).isTrue();
    }

    @Test
    void doitSeDeclarerConfigureAvecUneAdresse() {
        // Act
        boolean estConfiguree = canal(Duration.ofSeconds(1)).estConfiguree("SI_SPIN");

        // Assert
        assertThat(estConfiguree).isTrue();
    }

    @Test
    void doitRefuserUneAdresseNonChiffreeHorsDuPosteLocal() {
        // Act & Assert
        assertThatExceptionOfType(IllegalStateException.class)
                .isThrownBy(() -> new ProprietesSiSpin("http://si-spin.example", null, null, null, null));
    }

    @Test
    void doitMasquerLeJetonEtDonnerLesValeursParDefaut() {
        // Act
        ProprietesSiSpin proprietes = new ProprietesSiSpin("https://si-spin.example/declarations", " ", null, " ", null);

        // Assert
        assertThat(proprietes.toString()).contains("jeton=***");
        assertThat(proprietes.delai()).isEqualTo(Duration.ofSeconds(10));
        assertThat(proprietes.jetonPorteur()).isEmpty();
        assertThat(proprietes.version()).isEqualTo("2.5");
        assertThat(proprietes.typeMessage()).isEqualTo("ORU^R01");
    }

    @Test
    void doitRetenirLaVersionEtLeTypeConfigures() {
        // Act
        ProprietesSiSpin proprietes = new ProprietesSiSpin("", null, null, "2.5.1", "ADT^A08");

        // Assert
        assertThat(proprietes.version()).isEqualTo("2.5.1");
        assertThat(proprietes.typeMessage()).isEqualTo("ADT^A08");
    }

    @Test
    void doitRefuserUneChargeDUneAutreNature() {
        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(1)).envoyer("SI_SPIN",
                TransmissionFabrique.portage(ChargePortage.Mouvement.DEBUT, Optional.empty()), PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("transmission.charge-inattendue")));
        assertThat(recus).isEmpty();
    }
}
