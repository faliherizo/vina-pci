package ca.vinaitsolution.pci.notification.infrastructure;

import ca.vinaitsolution.pci.notification.application.vue.CourrielVue;
import ca.vinaitsolution.pci.notification.infrastructure.proprietes.ProprietesNotification;
import ca.vinaitsolution.pci.notification.infrastructure.redaction.adaptateur.RedactionNotificationMessagesAdaptateur;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** Courriel bilingue générique (CA-2) : lien absolu vers la vue, aucune donnée de l'événement, apostrophes rendues. */
class RedactionNotificationTest {

    private final RedactionNotificationMessagesAdaptateur redaction = new RedactionNotificationMessagesAdaptateur(messages(),
            new ProprietesNotification("https://pci.exemple.test/", "pci@exemple.ca", false, Duration.ofMinutes(1)));

    @Test
    void doitRedigerUnCourrielBilingueAvecLeLienDeLaVue() {
        // Act
        CourrielVue courriel = redaction.rediger("MESSAGE_EN_EXCEPTION", "/administration/integration", "hl7@exemple.ca");

        // Assert
        assertThat(courriel.destinataire()).isEqualTo("hl7@exemple.ca");
        assertThat(courriel.sujet()).isEqualTo("PCI — message d'interface en exception / IPC — interface message in exception");
        assertThat(courriel.corps()).contains("https://pci.exemple.test/administration/integration").contains("Un message d'interface")
                .contains("An interface message").doesNotContain("{0}").doesNotContain("''");
    }

    @Test
    void doitRedigerLAlertePorteurSansRenseignementDeSante() {
        // Act
        CourrielVue courriel = redaction.rediger("ALERTE_PORTEUR", "/alertes", "pci@exemple.ca");

        // Assert
        assertThat(courriel.sujet()).isEqualTo("PCI — nouvelle alerte de porteur / IPC — new carrier alert");
        assertThat(courriel.corps()).contains("https://pci.exemple.test/alertes").contains("aucun renseignement de santé")
                .contains("no health information");
    }

    private static ResourceBundleMessageSource messages() {
        ResourceBundleMessageSource messages = new ResourceBundleMessageSource();
        messages.setBasename("messages");
        messages.setDefaultEncoding("UTF-8");
        messages.setFallbackToSystemLocale(false);
        return messages;
    }
}
