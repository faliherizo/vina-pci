package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port de lecture des installations (ST-70 c), exécuté contre PostgreSQL et SQL Server : tri par code, activité évaluée
 * au jour demandé (fermeture exclue), unités de l'installation seulement, rien d'un autre tenant.
 */
public interface InstallationLectureContrat {

    LocalDate FERMETURE = LocalDate.parse("2027-03-31");

    InstallationLecture lecture();

    InstallationRepository installations();

    UniteRepository unites();

    @Test
    default void doitListerLesInstallationsDuTenantParCode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        installations().ajouter(OrganisationFabrique.installation(locataire, "HULL"));
        installations().ajouter(OrganisationFabrique.installation(locataire, "GAT"));
        installations().ajouter(OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "AYL"));

        // Act
        List<InstallationVue> liste = lecture().lister(locataire, FERMETURE);

        // Assert
        assertThat(liste).extracting(InstallationVue::code).containsExactly("GAT", "HULL");
        assertThat(liste).extracting(InstallationVue::nom).containsExactly("Hôpital GAT", "Hôpital HULL");
    }

    @Test
    default void doitTenirLInstallationPourActiveLaVeilleDeSaFermeture() {
        // Arrange
        Installation installation = installationFermee();

        // Act
        Optional<InstallationVue> veille = lecture().parIdentifiant(installation.locataire(), installation.id(), FERMETURE.minusDays(1));

        // Assert
        assertThat(veille).get().extracting(InstallationVue::estActive).isEqualTo(true);
    }

    @Test
    default void doitTenirLInstallationPourInactiveLeJourDeSaFermeture() {
        // Arrange
        Installation installation = installationFermee();

        // Act
        Optional<InstallationVue> jour = lecture().parIdentifiant(installation.locataire(), installation.id(), FERMETURE);

        // Assert
        assertThat(jour).get().extracting(InstallationVue::estActive).isEqualTo(false);
        assertThat(jour).get().extracting(InstallationVue::activeAu).isEqualTo(Optional.of(FERMETURE));
    }

    private Installation installationFermee() {
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        installation.fermer(FERMETURE);
        installations().mettreAJour(installation);
        return installation;
    }

    @Test
    default void doitNeRienRendreDUneInstallationDUnAutreTenant() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);

        // Act
        Optional<InstallationVue> lue = lecture().parIdentifiant(new LocataireId(UUID.randomUUID()), installation.id(), FERMETURE);

        // Assert
        assertThat(lue).isEmpty();
    }

    @Test
    default void doitListerLesUnitesDeLInstallationParCode() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        Installation autre = OrganisationFabrique.installation(installation.locataire(), "HULL");
        installations().ajouter(autre);
        Unite urgence = installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("URG"));
        unites().ajouter(urgence);
        unites().ajouter(installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("4E")));
        unites().ajouter(autre.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("5E")));
        InstallationVue vue = lecture().parIdentifiant(installation.locataire(), installation.id(), FERMETURE).orElseThrow();

        // Act
        List<UniteVue> liste = lecture().unites(installation.locataire(), vue);

        // Assert
        assertThat(liste).extracting(UniteVue::code).containsExactly("4E", "URG");
        assertThat(liste).extracting(UniteVue::installationId).containsOnly(installation.id().valeur());
        assertThat(lecture().unites(new LocataireId(UUID.randomUUID()), new InstallationId(installation.id().valeur()))).isEmpty();
    }
}
