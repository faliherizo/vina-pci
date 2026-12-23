package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalAdmissionAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesAdmission;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

/** Canal du système d'admission provisoire en HL7 v2 (ST-28, ADR 0038) contre un système d'admission simulé. */
class CanalAdmissionAdaptateurTest {

    private static final PatientTransmis PATIENT = new PatientTransmis("D-2002", LocalDate.of(1951, 3, 14), "M");
    private static final String AA = "MSH|^~\\&|ADMISSION|HULL|PCI|PCI|20261112230000||ACK|1|P|2.5\rMSA|AA|1\r";

    private final UUID installation = UUID.randomUUID();
    private final List<String> recus = new CopyOnWriteArrayList<>();
    private final List<String> autorisations = new CopyOnWriteArrayList<>();
    private HttpServer serveur;
    private int statut = 200;
    private String reponse = AA;

    @BeforeEach
    void demarrer() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/admission", echange -> {
            recus.add(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            autorisations.add(String.valueOf(echange.getRequestHeaders().getFirst("Authorization")));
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

    private CanalAdmissionAdaptateur canal(String jeton) {
        return new CanalAdmissionAdaptateur(new ProprietesAdmission("http://127.0.0.1:" + serveur.getAddress().getPort() + "/admission",
                jeton, Duration.ofSeconds(5), null, null));
    }

    @ParameterizedTest
    @CsvSource({"DEBUT, F", "FIN, D"})
    void doitTransmettreLeStatutDePorteurDansUnAdtA08(ChargePortage.Mouvement mouvement, String statutObx) {
        // Arrange
        ChargePortage charge = TransmissionFabrique.portage(mouvement, Optional.of(installation));

        // Act
        CanalTransmission.Resultat resultat = canal("jeton-exploitation").envoyer("ADMISSION", charge, PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.ACCEPTEE, Optional.empty()));
        assertThat(recus).singleElement().satisfies(message -> {
            assertThat(message.split("\r")).extracting(segment -> segment.substring(0, 3)).containsExactly("MSH", "EVN", "PID", "OBX");
            assertThat(message).contains("|ADT^A08|").contains("|P|2.5\r")
                    .contains("PID|1||D-2002^^^" + installation + "^MR||||19510314|M\r")
                    .contains("OBX|1|CWE|PORTEUR||" + charge.agent() + "||||||" + statutObx + "|||20261110\r");
            assertThat(message.split("\r")[0].split("\\|")[9]).hasSize(20).startsWith(String.valueOf(charge.survenuLe().toEpochMilli()));
        });
        assertThat(autorisations).containsExactly("Bearer jeton-exploitation");
    }

    @Test
    void doitEnvoyerSansJetonQuandLExploitationNEnFournitPas() {
        // Act
        canal(" ").envoyer("ADMISSION", TransmissionFabrique.portage(ChargePortage.Mouvement.DEBUT, Optional.empty()), PATIENT);

        // Assert
        assertThat(autorisations).containsExactly("null");
        assertThat(recus).singleElement().asString().contains("PID|1||D-2002^^^^MR");
    }

    @Test
    void doitNommerLeStatutDUneErreurClienteSansAccuse() {
        // Arrange
        statut = 422;
        reponse = "refus";

        // Act
        CanalTransmission.Resultat resultat = canal(null).envoyer("ADMISSION",
                TransmissionFabrique.portage(ChargePortage.Mouvement.FIN, Optional.of(installation)), PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("admission.http-422")));
    }

    @Test
    void doitRefuserUneChargeDUneAutreNature() {
        // Act
        CanalTransmission.Resultat resultat = canal(null).envoyer("ADMISSION",
                TransmissionFabrique.charge(UUID.randomUUID(), UUID.randomUUID()), PATIENT);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("transmission.charge-inattendue")));
        assertThat(recus).isEmpty();
    }

    @Test
    void doitResterNonConfigureSansAdresse() {
        // Arrange
        CanalAdmissionAdaptateur canal = new CanalAdmissionAdaptateur(new ProprietesAdmission("", null, null, null, null));

        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("ADMISSION",
                TransmissionFabrique.portage(ChargePortage.Mouvement.DEBUT, Optional.empty()), PATIENT);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.NON_CONFIGUREE);
        assertThat(canal.estConfiguree("ADMISSION")).isFalse();
        assertThat(canal("j").estConfiguree("ADMISSION")).isTrue();
    }

    @Test
    void doitRefuserUneAdresseNonChiffreeHorsDuPosteLocal() {
        // Act & Assert
        assertThatExceptionOfType(IllegalStateException.class)
                .isThrownBy(() -> new ProprietesAdmission("http://admission.example", null, null, null, null));
    }

    @Test
    void doitMasquerLeJetonEtDonnerLesValeursParDefaut() {
        // Act
        ProprietesAdmission proprietes = new ProprietesAdmission("https://admission.example/hl7", "secret", null, " ", " ");

        // Assert
        assertThat(proprietes.toString()).contains("jeton=***").doesNotContain("secret");
        assertThat(proprietes.delai()).isEqualTo(Duration.ofSeconds(10));
        assertThat(proprietes.version()).isEqualTo("2.5");
        assertThat(proprietes.typeMessage()).isEqualTo("ADT^A08");
    }

    @Test
    void doitRetenirLaVersionEtLeTypeConfigures() {
        // Act
        ProprietesAdmission proprietes = new ProprietesAdmission(null, null, Duration.ofSeconds(3), "2.5.1", "ADT^A31");

        // Assert
        assertThat(proprietes.version()).isEqualTo("2.5.1");
        assertThat(proprietes.typeMessage()).isEqualTo("ADT^A31");
        assertThat(proprietes.destination()).isEmpty();
    }
}
