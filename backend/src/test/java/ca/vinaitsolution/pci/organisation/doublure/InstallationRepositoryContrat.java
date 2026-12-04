package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.valeur.TypeInstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des ports d'écriture du module organisation, exécuté contre la doublure et contre PostgreSQL (LSP). */
public interface InstallationRepositoryContrat {

    InstallationRepository installations();

    UniteRepository unites();

    @Test
    default void doitRelireUneInstallationFermeeDansSonTenant() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        installation.fermer(LocalDate.parse("2027-03-31"));
        installations().mettreAJour(installation);

        // Act
        Optional<Installation> relue = installations().charger(installation.locataire(), installation.id());

        // Assert
        assertThat(relue).get().usingRecursiveComparison().isEqualTo(installation);
    }

    @Test
    default void doitRelireLeTypeDUneInstallation() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installation.classer(new TypeInstallationId(UUID.randomUUID()));
        installations().ajouter(installation);

        // Act
        Optional<Installation> relue = installations().charger(installation.locataire(), installation.id());

        // Assert
        assertThat(relue).get().extracting(Installation::type).isEqualTo(installation.type());
    }

    @Test
    default void doitNeRienRelireDepuisUnAutreTenant() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);

        // Act
        Optional<Installation> relue = installations().charger(new LocataireId(UUID.randomUUID()), installation.id());

        // Assert
        assertThat(relue).isEmpty();
    }

    @Test
    default void doitRefuserUnCodeDInstallationDejaUtiliseDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        installations().ajouter(OrganisationFabrique.installation(locataire, "HGAT"));
        Installation doublon = OrganisationFabrique.installation(locataire, "HGAT");

        // Act & Assert
        assertThatExceptionOfType(CodeDejaUtilise.class).isThrownBy(() -> installations().ajouter(doublon));
    }

    @Test
    default void doitRefuserUnCodeDUniteDejaUtiliseDansLInstallation() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        unites().ajouter(installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("4E")));
        var doublon = installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("4E"));

        // Act & Assert
        assertThatExceptionOfType(CodeDejaUtilise.class).isThrownBy(() -> unites().ajouter(doublon));
    }

    @Test
    default void doitRelireLaClienteleAttribueeAUneUnite() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        Unite unite = installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("PED"));
        unites().ajouter(unite);
        ClienteleId pediatrie = new ClienteleId(UUID.randomUUID());

        // Act
        unites().mettreAJour(unite.attribuerClientele(Optional.of(pediatrie)));

        // Assert
        assertThat(unites().charger(installation.locataire(), installation.id(), unite.id()))
                .get().extracting(Unite::clientele).isEqualTo(Optional.of(pediatrie));
        assertThat(unites().charger(new LocataireId(UUID.randomUUID()), installation.id(), unite.id())).isEmpty();
        assertThat(unites().charger(installation.locataire(), new InstallationId(UUID.randomUUID()), unite.id())).isEmpty();
    }

    @Test
    default void doitRetirerLaClienteleDUneUnite() {
        // Arrange
        Installation installation = OrganisationFabrique.installation(new LocataireId(UUID.randomUUID()), "HGAT");
        installations().ajouter(installation);
        Unite unite = installation.ouvrirUnite(new UniteId(UUID.randomUUID()), OrganisationFabrique.description("NEO"));
        unites().ajouter(unite);
        unites().mettreAJour(unite.attribuerClientele(Optional.of(new ClienteleId(UUID.randomUUID()))));

        // Act
        unites().mettreAJour(unite.attribuerClientele(Optional.empty()));

        // Assert
        assertThat(unites().charger(installation.locataire(), installation.id(), unite.id())).get()
                .extracting(Unite::clientele).isEqualTo(Optional.empty());
    }
}
