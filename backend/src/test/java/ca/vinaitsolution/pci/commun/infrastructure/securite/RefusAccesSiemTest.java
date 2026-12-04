package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.JournalCapture;
import ca.vinaitsolution.pci.support.Jetons;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ST-40, R-4 : chaque 401 et 403 est annoncé au SIEM (méthode, statut, tenant et sujet connus), jamais avec le chemin.
 */
class RefusAccesSiemTest extends IntegrationPostgres {

    private static final String DESTINATAIRES = "/api/v1/notifications/destinataires";
    private final UUID locataire = UUID.randomUUID();

    @Test
    void doitAnnoncerUneAuthentificationRefusee() throws Exception {
        // Arrange
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        mvc.perform(get(DESTINATAIRES)).andExpect(status().isUnauthorized());

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().extracting(JournalCapture::champs).isEqualTo(Map.of("event.kind", "event",
                "event.category", "authentication", "event.action", "authentification-refusee", "event.outcome", "failure",
                "http.request.method", "GET", "http.response.status_code", "401"));
    }

    @Test
    void doitAnnoncerUnAccesRefuseAvecLeTenantSansLeChemin() throws Exception {
        // Arrange
        String jeton = Jetons.porteur(locataire, "alerte.lire");
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        mvc.perform(get(DESTINATAIRES).header(HttpHeaders.AUTHORIZATION, jeton)).andExpect(status().isForbidden());

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().extracting(JournalCapture::champs).satisfies(champs -> assertThat(champs)
                .containsEntry("event.action", "acces-refuse").containsEntry("event.category", "iam")
                .containsEntry("http.response.status_code", "403").containsEntry("organization.id", locataire.toString())
                .containsKey("user.id").doesNotContainValue(DESTINATAIRES));
    }
}
