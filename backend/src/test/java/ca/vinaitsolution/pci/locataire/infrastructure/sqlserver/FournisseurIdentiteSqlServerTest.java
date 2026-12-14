package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.application.vue.FournisseurIdentiteVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationListeeVue;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.FournisseurIdentite;
import ca.vinaitsolution.pci.locataire.domaine.port.FournisseurIdentiteRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;
import ca.vinaitsolution.pci.locataire.doublure.FournisseurFabrique;
import ca.vinaitsolution.pci.locataire.doublure.FournisseurIdentiteContrat;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur.FournisseurIdentiteAdaptateur;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du fournisseur d'identité exécuté sur SQL Server (ST-70 c) ; recherche par émetteur, par code et liste publique par les
 * colonnes calculées du document JSON, unicité de l'émetteur par la colonne {@code cle_emetteur}.
 */
class FournisseurIdentiteSqlServerTest extends IntegrationSqlServer implements FournisseurIdentiteContrat {

    @Autowired
    private FournisseurIdentiteAdaptateur adaptateur;

    @Autowired
    private LocataireRepository registre;

    @Autowired
    private LocataireLecture lecture;

    @Override
    public FournisseurIdentiteRepository fournisseurs() {
        return adaptateur;
    }

    @Override
    public LocataireId tenant() {
        return InscriptionSqlServer.inscrire(registre);
    }

    @Test
    void doitTrouverLeTenantParSonEmetteurActifEtSonCode() {
        // Arrange
        FournisseurIdentite fournisseur = FournisseurFabrique.actif(tenant(), emetteur());
        adaptateur.enregistrer(fournisseur);
        String code = code(fournisseur.locataire());

        // Act
        Optional<FournisseurIdentiteVue> vue = adaptateur.actifParEmetteur(fournisseur.adresses().emetteur());

        // Assert
        assertThat(vue).get().extracting(FournisseurIdentiteVue::locataire).isEqualTo(fournisseur.locataire());
        assertThat(adaptateur.parCode(new CodeLocataire(code))).get().extracting(OrganisationVue::emetteur)
                .isEqualTo(fournisseur.adresses().emetteur());
        assertThat(adaptateur.actifParEmetteur("https://inconnu.exemple.ca/")).isEmpty();
    }

    @Test
    void doitNeListerQueLesOrganisationsVisiblesActives() {
        // Arrange
        FournisseurIdentite visible = FournisseurFabrique.visible(tenant(), emetteur());
        FournisseurIdentite masquee = FournisseurFabrique.actif(tenant(), emetteur());
        FournisseurIdentite inactive = FournisseurFabrique.fournisseur(tenant(), emetteur(), false);
        adaptateur.enregistrer(visible);
        adaptateur.enregistrer(masquee);
        adaptateur.enregistrer(inactive);

        // Act
        List<String> codes = adaptateur.visibles().stream().map(OrganisationListeeVue::code).toList();

        // Assert
        assertThat(codes).contains(code(visible.locataire())).doesNotContain(code(masquee.locataire()), code(inactive.locataire()));
        assertThat(adaptateur.actifParEmetteur(inactive.adresses().emetteur())).isEmpty();
    }

    private String code(LocataireId locataire) {
        return lecture.parIdentifiant(locataire).map(LocataireVue::code).orElseThrow();
    }

    private static String emetteur() {
        return "https://idp.exemple.ca/" + UUID.randomUUID();
    }
}
