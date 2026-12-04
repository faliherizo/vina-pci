package ca.vinaitsolution.pci.organisation.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.commande.DesignerCatalogueClientelesCommande;
import ca.vinaitsolution.pci.organisation.application.commande.DesignerCatalogueTypesCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.DesignerCatalogueClientelesGestionnaire;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.DesignerCatalogueTypesGestionnaire;
import ca.vinaitsolution.pci.organisation.application.port.CataloguesReferentiel;
import ca.vinaitsolution.pci.organisation.application.requete.LireParametresOrganisationRequete;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.LireParametresOrganisationGestionnaire;
import ca.vinaitsolution.pci.organisation.application.vue.CatalogueDisponibleVue;
import ca.vinaitsolution.pci.organisation.application.vue.ParametresOrganisationVue;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CatalogueTypesId;
import ca.vinaitsolution.pci.organisation.doublure.ParametresOrganisationMemoire;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Désignation du catalogue des types d'installation par le tenant (MT-04, CA-7) : aucun nom de catalogue figé. */
class ParametresOrganisationTest {

    private static final CatalogueDisponibleVue NATURES = new CatalogueDisponibleVue(UUID.randomUUID(), "natures-de-site",
            Map.of("fr-CA", "Natures de site"));
    /** Catalogue du tenant au-delà de la borne de la liste proposée (plus de 200 catalogues). */
    private static final CatalogueDisponibleVue HORS_BORNE = new CatalogueDisponibleVue(UUID.randomUUID(), "zz-types",
            Map.of("fr-CA", "Types au-delà de la borne"));
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final ParametresOrganisationMemoire memoire = new ParametresOrganisationMemoire();
    private final CataloguesReferentiel catalogues = new CataloguesReferentiel() {
        @Override
        public List<CatalogueDisponibleVue> catalogues(LocataireId tenant) {
            return List.of(NATURES);
        }

        @Override
        public Optional<CatalogueDisponibleVue> catalogue(LocataireId tenant, CatalogueTypesId catalogue) {
            return Stream.of(NATURES, HORS_BORNE).filter(connu -> connu.id().equals(catalogue.valeur())).findFirst();
        }

        @Override
        public List<TypeInstallationVue> valeurs(LocataireId tenant, CatalogueTypesId catalogue) {
            return List.of();
        }
    };
    private final DesignerCatalogueTypesGestionnaire designation = new DesignerCatalogueTypesGestionnaire(memoire,
            catalogues);
    private final LireParametresOrganisationGestionnaire lecture = new LireParametresOrganisationGestionnaire(memoire,
            catalogues);
    private final DesignerCatalogueClientelesGestionnaire clienteles = new DesignerCatalogueClientelesGestionnaire(memoire, catalogues);

    @Test
    void doitDesignerUnCatalogueQuelconqueDuTenant() {
        // Act
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(NATURES.id())));

        // Assert
        assertThat(memoire.charger(locataire).catalogueTypes()).contains(new CatalogueTypesId(NATURES.id()));
    }

    @Test
    void doitDesignerUnCatalogueAuDelaDeLaBorneDeLaListe() {
        // Act
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(HORS_BORNE.id())));

        // Assert
        assertThat(memoire.charger(locataire).catalogueTypes()).contains(new CatalogueTypesId(HORS_BORNE.id()));
    }

    @Test
    void doitProposerLeCatalogueDesigneMemeAuDelaDeLaBorne() {
        // Arrange
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(HORS_BORNE.id())));

        // Act
        ParametresOrganisationVue vue = lecture.traiter(new LireParametresOrganisationRequete(locataire));

        // Assert
        assertThat(vue.catalogues()).containsExactly(NATURES, HORS_BORNE);
    }

    @Test
    void doitRefuserUnCatalogueInconnuDuTenant() {
        // Arrange
        DesignerCatalogueTypesCommande commande = new DesignerCatalogueTypesCommande(locataire,
                Optional.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(commande))
                .extracting(ValidationEchouee::erreurs).asList()
                .containsExactly(new ErreurChamp("catalogueTypesInstallationId",
                        "organisation.parametres.catalogue-inconnu"));
    }

    @Test
    void doitRetirerLaDesignation() {
        // Arrange
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(NATURES.id())));

        // Act
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.empty()));

        // Assert
        assertThat(memoire.charger(locataire).catalogueTypes()).isEmpty();
    }

    @Test
    void doitLireLaDesignationEtLesCataloguesProposes() {
        // Arrange
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(NATURES.id())));

        // Act
        ParametresOrganisationVue vue = lecture.traiter(new LireParametresOrganisationRequete(locataire));

        // Assert
        assertThat(vue).isEqualTo(new ParametresOrganisationVue(Optional.of(NATURES.id()), Optional.empty(), List.of(NATURES)));
    }

    @Test
    void doitDesignerLeCatalogueDesClientelesSansToucherAuxTypes() {
        // Arrange
        designation.traiter(new DesignerCatalogueTypesCommande(locataire, Optional.of(NATURES.id())));

        // Act
        clienteles.traiter(new DesignerCatalogueClientelesCommande(locataire, Optional.of(HORS_BORNE.id())));

        // Assert
        assertThat(lecture.traiter(new LireParametresOrganisationRequete(locataire))).isEqualTo(new ParametresOrganisationVue(
                Optional.of(NATURES.id()), Optional.of(HORS_BORNE.id()), List.of(NATURES, HORS_BORNE)));
    }

    @Test
    void doitRefuserUnCatalogueDesClientelesInconnu() {
        // Arrange
        DesignerCatalogueClientelesCommande commande = new DesignerCatalogueClientelesCommande(locataire, Optional.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> clienteles.traiter(commande))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("catalogueClientelesId", "organisation.parametres.catalogue-inconnu")));
    }

    @Test
    void doitRetirerLaDesignationDuCatalogueDesClienteles() {
        // Arrange
        clienteles.traiter(new DesignerCatalogueClientelesCommande(locataire, Optional.of(NATURES.id())));

        // Act
        clienteles.traiter(new DesignerCatalogueClientelesCommande(locataire, Optional.empty()));

        // Assert
        assertThat(memoire.charger(locataire).catalogueClienteles()).isEmpty();
    }
}
