package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ModulesInactifs;
import ca.vinaitsolution.pci.commun.application.port.PlafondLicences;
import ca.vinaitsolution.pci.commun.application.port.RegistreLocataires;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.RepertoireLocatairesActifs;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MotifSuspension;
import ca.vinaitsolution.pci.locataire.doublure.LocataireFabrique;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Lectures faites à chaque requête dans la portée du tenant lui-même (ADR 0011, ADR 0019, ADR 0020) et répertoire des tenants actifs
 * (MT-08), sur SQL Server (ST-70 c) : le prédicat du registre ne montre au tenant que sa ligne.
 */
class PublicationLocataireSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private LocataireRepository registre;

    @Autowired
    private ModulesLocataireRepository modules;

    @Autowired
    private RegistreLocataires registreActifs;

    @Autowired
    private ModulesInactifs inactifs;

    @Autowired
    private PlafondLicences plafond;

    @Autowired
    private RepertoireLocatairesActifs repertoire;

    @Test
    void doitLireDansLaPorteeDuTenantSonStatutSesModulesEtSonPlafond() {
        // Arrange
        Locataire locataire = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        registre.ajouter(locataire);
        modules.enregistrer(new ModulesLocataire(locataire.id(), Set.of(new CodeModule("alerte"), new CodeModule("eclosion"))));

        // Act
        boolean estActif = registreActifs.estActif(locataire.id());

        // Assert
        assertThat(estActif).isTrue();
        assertThat(registreActifs.estAdministrateurInitial(locataire.id(), "admin@cisss-outaouais")).isTrue();
        assertThat(registreActifs.estAdministrateurInitial(locataire.id(), "autre@cisss-outaouais")).isFalse();
        assertThat(inactifs.modulesInactifs(locataire.id())).containsExactlyInAnyOrder("alerte", "eclosion");
        assertThat(plafond.plafond(locataire.id())).isEmpty();
    }

    @Test
    void doitRefuserUnTenantInconnuOuSuspendu() {
        // Arrange
        Locataire suspendu = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        registre.ajouter(suspendu);
        suspendu.suspendre(new MotifSuspension("Contrat suspendu"));
        registre.mettreAJour(suspendu);
        LocataireId inconnu = new LocataireId(UUID.randomUUID());

        // Act
        boolean estActif = registreActifs.estActif(suspendu.id());

        // Assert
        assertThat(estActif).isFalse();
        assertThat(registreActifs.estActif(inconnu)).isFalse();
        assertThat(inactifs.modulesInactifs(inconnu)).isEmpty();
    }

    @Test
    void doitRepertorierLesTenantsActifsSeulement() {
        // Arrange
        Locataire actif = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        Locataire suspendu = LocataireFabrique.locataire(LocataireFabrique.codeUnique());
        registre.ajouter(actif);
        registre.ajouter(suspendu);
        suspendu.suspendre(new MotifSuspension("Contrat suspendu"));
        registre.mettreAJour(suspendu);

        // Act
        Page<String> actifs = repertoire.actifs(new Pagination(1, Pagination.TAILLE_MAXIMALE));

        // Assert
        assertThat(actifs.elements()).contains(actif.id().valeur().toString()).doesNotContain(suspendu.id().valeur().toString());
    }
}
