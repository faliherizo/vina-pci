package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.port.IntegrationLecture;
import ca.vinaitsolution.pci.integration.application.vue.ConnecteurVue;
import ca.vinaitsolution.pci.integration.application.vue.MessageVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.entite.MessageEntrant;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;
import ca.vinaitsolution.pci.integration.domaine.port.MessageRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageId;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lecture de l'intégration (UI-22, UI-23 ; ST-70 d), exécutée contre chaque moteur : connecteurs du seul tenant triés par code,
 * messages en exception du plus récent au plus ancien, par page, avec leur total.
 */
public interface IntegrationLectureContrat {

    ConnecteurRepository connecteurs();

    MessageRepository messages();

    IntegrationLecture lecture();

    @Test
    default void doitListerLesConnecteursDuSeulTenantTriesParCode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        connecteurs().ajouter(IntegrationFabrique.connecteur(locataire, "SICHELD", UUID.randomUUID()));
        connecteurs().ajouter(IntegrationFabrique.connecteur(locataire, "CLINIBASE", UUID.randomUUID()));
        connecteurs().ajouter(IntegrationFabrique.connecteur(new LocataireId(UUID.randomUUID()), "AUTRE", UUID.randomUUID()));

        // Act
        List<ConnecteurVue> lus = lecture().connecteurs(locataire);

        // Assert
        assertThat(lus).extracting(ConnecteurVue::code).containsExactly("CLINIBASE", "SICHELD");
    }

    @Test
    default void doitPaginerLesSeulesExceptionsDuPlusRecentAuPlusAncien() {
        // Arrange
        Connecteur connecteur = IntegrationFabrique.connecteur(new LocataireId(UUID.randomUUID()), "CLINIBASE", UUID.randomUUID());
        connecteurs().ajouter(connecteur);
        recu(connecteur, "MSG-1", StatutMessage.EXCEPTION, "2026-11-02T08:00:00Z");
        recu(connecteur, "MSG-2", StatutMessage.EXCEPTION, "2026-11-02T10:00:00Z");
        recu(connecteur, "MSG-3", StatutMessage.EXCEPTION, "2026-11-02T09:00:00Z");
        recu(connecteur, "MSG-4", StatutMessage.TRAITE, "2026-11-02T11:00:00Z");

        // Act
        Page<MessageVue> page = lecture().exceptions(connecteur.locataire(), new Pagination(1, 2));

        // Assert
        assertThat(page.elements()).extracting(MessageVue::controle).containsExactly("MSG-2", "MSG-3");
        assertThat(page.total()).isEqualTo(3);
    }

    private void recu(Connecteur connecteur, String controle, StatutMessage statut, String moment) {
        messages().enregistrer(new MessageEntrant(new MessageId(UUID.randomUUID()), connecteur.locataire(), connecteur.id(),
                new MessageEntrant.Reception(controle, "A01", statut, statut == StatutMessage.EXCEPTION
                        ? Optional.of("integration.unite-inconnue") : Optional.empty(), Instant.parse(moment))));
    }
}
