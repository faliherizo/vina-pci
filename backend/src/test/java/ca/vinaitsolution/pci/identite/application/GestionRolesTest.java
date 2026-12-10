package ca.vinaitsolution.pci.identite.application;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.application.commande.ModifierRoleCommande;
import ca.vinaitsolution.pci.identite.application.commande.RetirerRoleCommande;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.ModifierRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.commande.gestionnaire.RetirerRoleGestionnaire;
import ca.vinaitsolution.pci.identite.application.validator.ModifierRoleValidator;
import ca.vinaitsolution.pci.identite.domaine.entite.Role;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleDetenuParLeDemandeur;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleEncoreAttribue;
import ca.vinaitsolution.pci.identite.domaine.exception.RoleIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;
import ca.vinaitsolution.pci.identite.domaine.valeur.PorteeAttribution;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.doublure.IdentiteFabrique;
import ca.vinaitsolution.pci.identite.doublure.IdentiteMemoire;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Redéfinition et retrait d'un rôle (ST-69) contre la doublure en mémoire ; séparation des pouvoirs (ADR 0062). */
class GestionRolesTest {

    private static final Acteur DEMANDEUR = new Acteur("administratrice");
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final IdentiteMemoire memoire = new IdentiteMemoire();
    private final ModifierRoleGestionnaire modification = new ModifierRoleGestionnaire(
            new ModifierRoleValidator(() -> Set.of("patient.lire", "organisation.lire", "surveillance.lire"), memoire, memoire),
            memoire);
    private final RetirerRoleGestionnaire retrait = new RetirerRoleGestionnaire(memoire, memoire);
    private final Role role = IdentiteFabrique.role(locataire, "conseillere-pci", "patient.lire");

    @Test
    void doitRedefinirLeNomEtLesPermissionsEnGardantLeCode() {
        // Arrange
        memoire.ajouter(role);

        // Act
        modification.traiter(commande("Conseillère en PCI", Set.of("organisation.lire", "surveillance.lire")));

        // Assert
        Role relu = memoire.charger(locataire, role.id()).orElseThrow();
        assertThat(relu.definition().code()).isEqualTo(role.definition().code());
        assertThat(relu.definition().nom().valeur()).isEqualTo("Conseillère en PCI");
        assertThat(relu.permissions().codes()).containsExactlyInAnyOrder("organisation.lire", "surveillance.lire");
    }

    @Test
    void doitRefuserDeRedefinirUnRoleInconnuDuTenant() {
        // Arrange
        memoire.ajouter(IdentiteFabrique.role(new LocataireId(UUID.randomUUID()), "autre", "patient.lire"));
        ModifierRoleCommande commande = new ModifierRoleCommande(locataire, DEMANDEUR, new RoleId(UUID.randomUUID()), "Nom",
                Set.of("patient.lire"));

        // Act & Assert
        assertThatExceptionOfType(RoleIntrouvable.class).isThrownBy(() -> modification.traiter(commande));
    }

    @Test
    void doitRefuserQueLeDemandeurRedefinisseUnRoleQuIlDetient() {
        // Arrange
        memoire.ajouter(role);
        attribuer(DEMANDEUR.sujet(), role);
        ModifierRoleCommande commande = commande("Conseillère PCI", Set.of("patient.lire", "organisation.lire"));

        // Act & Assert
        assertThatExceptionOfType(RoleDetenuParLeDemandeur.class).isThrownBy(() -> modification.traiter(commande));
    }

    @Test
    void doitPermettreDeRedefinirUnRoleDetenuParUneAutrePersonne() {
        // Arrange
        memoire.ajouter(role);
        attribuer("jtremblay", role);

        // Act
        modification.traiter(commande("Conseillère PCI", Set.of("organisation.lire")));

        // Assert
        assertThat(memoire.charger(locataire, role.id())).get().extracting(relu -> relu.permissions().codes())
                .isEqualTo(Set.of("organisation.lire"));
    }

    @Test
    void doitRapporterLeNomEtLesPermissionsInvalidesEnUnePasse() {
        // Arrange
        memoire.ajouter(role);
        ModifierRoleCommande commande = commande("", Set.of());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> modification.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asList().extracting(erreur -> ((ErreurChamp) erreur).champ())
                .containsExactly("nom", "permissions");
    }

    @Test
    void doitRefuserUnePermissionInconnueDuLogiciel() {
        // Arrange
        memoire.ajouter(role);
        ModifierRoleCommande commande = commande("Conseillère PCI", Set.of("patient.lire", "patient.tout"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> modification.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asList()
                .containsExactly(new ErreurChamp("permissions", "identite.role.permission-inconnue"));
    }

    @Test
    void doitRefuserUnePermissionDeLaConsolePlateforme() {
        // Arrange
        memoire.ajouter(role);
        ModifierRoleCommande commande = commande("Conseillère PCI", Set.of("plateforme.locataires.lire"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> modification.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asList()
                .containsExactly(new ErreurChamp("permissions", "identite.role.permissions-invalides"));
    }

    @Test
    void doitRetirerUnRoleQuePersonneNeDetient() {
        // Arrange
        memoire.ajouter(role);

        // Act
        retrait.traiter(new RetirerRoleCommande(locataire, role.id()));

        // Assert
        assertThat(memoire.charger(locataire, role.id())).isEmpty();
    }

    @Test
    void doitRefuserDeRetirerUnRoleEncoreAttribue() {
        // Arrange
        memoire.ajouter(role);
        attribuer("jtremblay", role);
        RetirerRoleCommande commande = new RetirerRoleCommande(locataire, role.id());

        // Act & Assert
        assertThatExceptionOfType(RoleEncoreAttribue.class).isThrownBy(() -> retrait.traiter(commande));
    }

    @Test
    void doitRefuserDeRetirerUnRoleInconnuDuTenant() {
        // Arrange
        RetirerRoleCommande commande = new RetirerRoleCommande(locataire, new RoleId(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(RoleIntrouvable.class).isThrownBy(() -> retrait.traiter(commande));
    }

    @Test
    void doitConsignerLaModificationAuJournalDeConfiguration() throws NoSuchMethodException {
        // Act
        ModificationConfiguration modifier = ModifierRoleGestionnaire.class.getMethod("traiter", ModifierRoleCommande.class)
                .getAnnotation(ModificationConfiguration.class);

        // Assert
        assertThat(modifier).extracting(ModificationConfiguration::domaine, ModificationConfiguration::objet)
                .containsExactly("identite.role.modifier", "role");
    }

    @Test
    void doitConsignerLeRetraitAuJournalDeConfiguration() throws NoSuchMethodException {
        // Act
        ModificationConfiguration retirer = RetirerRoleGestionnaire.class.getMethod("traiter", RetirerRoleCommande.class)
                .getAnnotation(ModificationConfiguration.class);

        // Assert
        assertThat(retirer).extracting(ModificationConfiguration::domaine, ModificationConfiguration::objet)
                .containsExactly("identite.role.retirer", "role");
    }

    private ModifierRoleCommande commande(String nom, Set<String> permissions) {
        return new ModifierRoleCommande(locataire, DEMANDEUR, role.id(), nom, permissions);
    }

    private void attribuer(String sujet, Role attribue) {
        Utilisateur utilisateur = IdentiteFabrique.utilisateur(locataire, sujet);
        memoire.ajouter(utilisateur);
        memoire.ajouter(utilisateur.attribuer(new AttributionId(UUID.randomUUID()), attribue,
                new PorteeAttribution(Optional.empty())));
    }
}
