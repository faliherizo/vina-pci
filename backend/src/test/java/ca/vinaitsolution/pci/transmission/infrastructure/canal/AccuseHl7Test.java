package ca.vinaitsolution.pci.transmission.infrastructure.canal;

import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Issue;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission.Resultat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Lecture de l'accusé synchrone (ADR 0022) aux bornes exactes : statuts 399, 400, 499, 500 ; MSA réduit ; motif de 200 caractères. */
class AccuseHl7Test {

    private static final HttpRequest REQUETE = HttpRequest.newBuilder(URI.create("http://localhost/hl7")).build();

    @ParameterizedTest
    @CsvSource(value = {"399, MSA|AA, ACCEPTEE", "399, MSA|ZZ, INDISPONIBLE", "400, AUCUN, REFUSEE", "400, MSA|AA, REFUSEE", "499, MSA|AA, REFUSEE",
            "500, MSA|AE, INDISPONIBLE", "200, MSA|CR, REFUSEE"}, nullValues = "AUCUN")
    void doitClasserLAccuseSelonLeStatutEtLeCode(int statut, String corps, Issue attendue) throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(statut, corps), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat.issue()).isEqualTo(attendue);
    }

    @Test
    void doitIgnorerUnMsaSansCodeDAccuse() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSH|^~\\&\rMSA"), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat.issue()).isEqualTo(Issue.INDISPONIBLE);
    }

    @Test
    void doitPrendreLeMotifDuQuatriemeChampDuMsa() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSA|AE|M-1|Patient inconnu"), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat).isEqualTo(new Resultat(Issue.REFUSEE, Optional.of("Patient inconnu")));
    }

    @Test
    void doitMotiverParLeStatutUnMsaSansMotif() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSA|AE|M-1"), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat).isEqualTo(new Resultat(Issue.REFUSEE, Optional.of("transmission.spin.http-200")));
    }

    @Test
    void doitMotiverParLeStatutUnMsaAuMotifBlanc() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSA|AE|M-1|   "), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat).isEqualTo(new Resultat(Issue.REFUSEE, Optional.of("transmission.spin.http-200")));
    }

    @Test
    void doitGarderEntierUnMotifDeDeuxCentsCaracteres() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSA|AE|M-1|" + "m".repeat(200)), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat.motif()).contains("m".repeat(200));
    }

    @Test
    void doitTronquerUnMotifTropLong() throws Exception {
        // Act
        Resultat resultat = MessagesHl7.envoyer(client(200, "MSA|AE|M-1|" + "m".repeat(201)), REQUETE, "transmission.spin");

        // Assert
        assertThat(resultat.motif()).contains("m".repeat(200));
    }

    @SuppressWarnings("unchecked")
    private static HttpClient client(int statut, String corps) throws IOException, InterruptedException {
        HttpResponse<String> reponse = mock(HttpResponse.class);
        when(reponse.statusCode()).thenReturn(statut);
        when(reponse.body()).thenReturn(corps);
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(reponse);
        return client;
    }
}
