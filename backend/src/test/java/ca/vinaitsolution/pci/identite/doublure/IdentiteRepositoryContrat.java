package ca.vinaitsolution.pci.identite.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Attribution;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.exception.AttributionDejaExistante;
import ca.vinaitsolution.pci.identite.domaine.exception.CodeRoleDejaUtilise;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleEncoreAttribue;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.exception.SujetDejaInscrit;
import ca.vinaitsolution.pci.identite.domaine.port.AttributionRepository;
import ca.vinaitsolution.pci.identite.domaine.port.RoleRepository;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;
import ca.vinaitsolution.pci.identite.domaine.valeur.NomRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PermissionsRole;
import ca.vinaitsolution.pci.identite.domaine.valeur.PorteeAttribution;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des ports d'écriture des accès (MT-07), exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface IdentiteRepositoryContrat {

    RoleRepository roles();

    UtilisateurRepository utilisateurs();

    AttributionRepository attributions();

    @Test
    default void doitRelireUnRoleEtSesPermissionsDansSonTenantSeulement() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "conseillere-pci", "patient.lire",
                "organisation.lire");
        roles().ajouter(role);

        // Act
        Optional<Role> autreTenant = roles().charger(new LocataireId(UUID.randomUUID()), role.id());

        // Assert
        assertThat(roles().charger(role.locataire(), role.id())).contains(role);
        assertThat(autreTenant).isEmpty();
    }

    @Test
    default void doitRefuserUnCodeDeRoleDejaUtilise() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        roles().ajouter(IdentiteFabrique.role(locataire, "conseillere-pci", "patient.lire"));
        Role doublon = IdentiteFabrique.role(locataire, "conseillere-pci", "patient.creer");

        // Act & Assert
        assertThatExceptionOfType(CodeRoleDejaUtilise.class).isThrownBy(() -> roles().ajouter(doublon));
    }

    @Test
    default void doitRelireUnUtilisateurDesactive() {
        // Arrange
        Utilisateur utilisateur = IdentiteFabrique.utilisateur(new LocataireId(UUID.randomUUID()), "jtremblay");
        utilisateurs().ajouter(utilisateur);
        utilisateur.desactiver();
        utilisateurs().mettreAJour(utilisateur);

        // Act
        Optional<Utilisateur> relu = utilisateurs().charger(utilisateur.locataire(), utilisateur.id());

        // Assert
        assertThat(relu).get().usingRecursiveComparison().isEqualTo(utilisateur);
    }

    @Test
    default void doitRefuserUnSujetDejaInscrit() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        utilisateurs().ajouter(IdentiteFabrique.utilisateur(locataire, "jtremblay"));
        Utilisateur doublon = IdentiteFabrique.utilisateur(locataire, "jtremblay");

        // Act & Assert
        assertThatExceptionOfType(SujetDejaInscrit.class).isThrownBy(() -> utilisateurs().ajouter(doublon));
    }

    @Test
    default void doitCompterLesSeulsUtilisateursActifsDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        utilisateurs().ajouter(IdentiteFabrique.utilisateur(locataire, "jtremblay"));
        Utilisateur desactive = IdentiteFabrique.utilisateur(locataire, "mgagnon");
        utilisateurs().ajouter(desactive);
        desactive.desactiver();
        utilisateurs().mettreAJour(desactive);
        utilisateurs().ajouter(IdentiteFabrique.utilisateur(new LocataireId(UUID.randomUUID()), "jtremblay"));

        // Act
        long actifs = utilisateurs().compterActifs(locataire);

        // Assert
        assertThat(actifs).isEqualTo(1);
    }

    @Test
    default void doitAjouterPuisRetirerUneAttribution() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);

        // Act
        attributions().retirer(attribution);

        // Assert
        assertThat(attributions().charger(attribution.locataire(), attribution.id())).isEmpty();
    }

    @Test
    default void doitRelireUneAttributionLimiteeAUneInstallation() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.installation(UUID.randomUUID()));

        // Act
        attributions().ajouter(attribution);

        // Assert
        assertThat(attributions().charger(attribution.locataire(), attribution.id())).contains(attribution);
    }

    @Test
    default void doitRefuserUneAttributionEnDouble() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);
        Attribution doublon = new Attribution(new AttributionId(UUID.randomUUID()), attribution.locataire(),
                attribution.cible(), attribution.portee());

        // Act & Assert
        assertThatExceptionOfType(AttributionDejaExistante.class).isThrownBy(() -> attributions().ajouter(doublon));
    }

    @Test
    default void doitRedefinirUnRoleEtRelireSesNouvellesPermissions() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "pilote", "organisation.lire", "referentiel.lire");
        roles().ajouter(role);
        Role redefini = role.redefinir(new NomRole("Pilote applicatif"), new PermissionsRole(Set.of("identite.lire")));

        // Act
        roles().mettreAJour(redefini);

        // Assert
        assertThat(roles().charger(role.locataire(), role.id())).contains(redefini);
    }

    @Test
    default void doitRefuserDeRedefinirUnRoleAbsentDuTenant() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "pilote", "organisation.lire");

        // Act & Assert
        assertThatExceptionOfType(RoleIntrouvable.class).isThrownBy(() -> roles().mettreAJour(role));
    }

    @Test
    default void doitRetirerUnRoleSansAttribution() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "pilote", "organisation.lire");
        roles().ajouter(role);

        // Act
        roles().retirer(role);

        // Assert
        assertThat(roles().charger(role.locataire(), role.id())).isEmpty();
    }

    @Test
    default void doitRefuserDeRetirerUnRoleEncoreAttribue() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.installation(UUID.randomUUID()));
        attributions().ajouter(attribution);
        Role role = roles().charger(attribution.locataire(), attribution.cible().role()).orElseThrow();

        // Act & Assert
        assertThatExceptionOfType(RoleEncoreAttribue.class).isThrownBy(() -> roles().retirer(role));
    }

    @Test
    default void doitDireQuUnRoleDesigneParUneAttributionEstAttribue() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);

        // Act
        boolean attribue = attributions().estAttribue(attribution.locataire(), attribution.cible().role());

        // Assert
        assertThat(attribue).isTrue();
    }

    @Test
    default void doitIgnorerLesAttributionsDUnAutreTenant() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);

        // Act
        boolean attribue = attributions().estAttribue(new LocataireId(UUID.randomUUID()), attribution.cible().role());

        // Assert
        assertThat(attribue).isFalse();
    }

    @Test
    default void doitDireQueLeSujetAttributaireDetientLeRole() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.installation(UUID.randomUUID()));
        attributions().ajouter(attribution);

        // Act
        boolean detenu = attributions().estDetenuPar(attribution.locataire(), attribution.cible().role(),
                new SujetUtilisateur("jtremblay"));

        // Assert
        assertThat(detenu).isTrue();
    }

    @Test
    default void doitDireQuUnAutreSujetNeDetientPasLeRole() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);

        // Act
        boolean detenu = attributions().estDetenuPar(attribution.locataire(), attribution.cible().role(),
                new SujetUtilisateur("mgagnon"));

        // Assert
        assertThat(detenu).isFalse();
    }

    @Test
    default void doitIgnorerLeDetenteurDansUnAutreTenant() {
        // Arrange
        Attribution attribution = attribution(PorteeAttribution.toutLeTenant());
        attributions().ajouter(attribution);

        // Act
        boolean detenu = attributions().estDetenuPar(new LocataireId(UUID.randomUUID()), attribution.cible().role(),
                new SujetUtilisateur("jtremblay"));

        // Assert
        assertThat(detenu).isFalse();
    }

    @Test
    default void doitDireQuUnRoleSansAttributionNEstPasAttribue() {
        // Arrange
        Role role = IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "pilote", "organisation.lire");
        roles().ajouter(role);

        // Act
        boolean attribue = attributions().estAttribue(role.locataire(), role.id());

        // Assert
        assertThat(attribue).isFalse();
    }

    private Attribution attribution(PorteeAttribution portee) {
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Role role = IdentiteFabrique.role(locataire, "conseillere-pci", "patient.lire");
        roles().ajouter(role);
        Utilisateur utilisateur = IdentiteFabrique.utilisateur(locataire, "jtremblay");
        utilisateurs().ajouter(utilisateur);
        return utilisateur.attribuer(new AttributionId(UUID.randomUUID()), role, portee);
    }
}
