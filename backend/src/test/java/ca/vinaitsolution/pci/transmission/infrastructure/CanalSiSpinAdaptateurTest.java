package ca.vinaitsolution.pci.transmission.infrastructure;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.infrastructure.canal.adaptateur.CanalSiSpinAdaptateur;
import ca.vinaitsolution.pci.transmission.infrastructure.proprietes.ProprietesSiSpin;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Canal SI-SPIN provisoire (ST-07 b, ADR 0022) contre un SI-SPIN simulé : accusés, erreurs, délai, minimisation. */
class CanalSiSpinAdaptateurTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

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
                "jeton-exploitation", delai), JSON);
    }

    private void repondre(int code, String corps) {
        statut = code;
        reponse = corps;
    }

    @Test
    void doitTransmettreUnDocumentMinimiseEtRecevoirLAcceptation() {
        // Arrange
        repondre(200, "{\"statut\": \"ACCEPTE\"}");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.ACCEPTEE, Optional.empty()));
        assertThat(recus).singleElement().satisfies(document -> assertThat(JSON.readTree(document).propertyNames())
                .containsExactlyInAnyOrder("format", "cas", "programme", "installation", "dateDebut", "etat", "decideLe"));
        assertThat(autorisations).containsExactly("Bearer jeton-exploitation");
    }

    @Test
    void doitPasserEnExceptionSurUnRefusMotive() {
        // Arrange
        repondre(200, "{\"statut\": \"REFUSE\", \"motif\": \"Programme non déclarable\"}");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("Programme non déclarable")));
    }

    @Test
    void doitRefuserUneErreurClienteIllisibleAvecSonStatutEtTronquerUnMotifTropLong() {
        // Arrange
        repondre(422, "{\"statut\": \"REFUSE\", \"motif\": \"" + "x".repeat(300) + "\"}");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.REFUSEE);
        assertThat(resultat.motif()).get().asString().hasSize(200);
    }

    @Test
    void doitNommerLeStatutDUneErreurClienteSansMotif() {
        // Arrange
        repondre(400, "requête invalide");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat).isEqualTo(new CanalTransmission.Resultat(Issue.REFUSEE, Optional.of("si-spin.http-400")));
    }

    @Test
    void doitReessayerPlusTardSurUneErreurServeur() {
        // Arrange
        repondre(503, "");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardSurUnAccuseIllisibleOuInconnu() {
        // Arrange
        repondre(200, "{\"statut\": \"EN_COURS\"}");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardSurUneReponseNonJson() {
        // Arrange
        repondre(200, "<html>maintenance</html>");

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofSeconds(5)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardQuandSiSpinDepasseLeDelai() {
        // Arrange
        repondre(200, "{\"statut\": \"ACCEPTE\"}");
        attente = Duration.ofSeconds(2);

        // Act
        CanalTransmission.Resultat resultat = canal(Duration.ofMillis(200)).envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitReessayerPlusTardQuandSiSpinEstArrete() {
        // Arrange
        CanalSiSpinAdaptateur canal = canal(Duration.ofSeconds(1));
        serveur.stop(0);

        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitRendreLaMainSansPerdreLInterruption() {
        // Arrange
        repondre(200, "{\"statut\": \"ACCEPTE\"}");
        attente = Duration.ofSeconds(2);
        CanalSiSpinAdaptateur canal = canal(Duration.ofSeconds(5));
        Thread.currentThread().interrupt();

        // Act
        CanalTransmission.Resultat resultat = canal.envoyer("SI_SPIN", charge);

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
        assertThat(Thread.interrupted()).isTrue();
    }

    @Test
    void doitRefuserUneAdresseNonChiffreeHorsDuPosteLocal() {
        // Act & Assert
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> new ProprietesSiSpin("http://si-spin.example", null, null));
    }

    @Test
    void doitMasquerLeJetonEtDonnerUnDelaiParDefaut() {
        // Act
        ProprietesSiSpin proprietes = new ProprietesSiSpin("https://si-spin.example/declarations", " ", null);

        // Assert
        assertThat(proprietes.toString()).contains("jeton=***");
        assertThat(proprietes.delai()).isEqualTo(Duration.ofSeconds(10));
        assertThat(proprietes.jetonPorteur()).isEmpty();
    }
}
