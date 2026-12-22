package ca.vinaitsolution.pci.laboratoire.infrastructure.publication;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.ParametresLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CodesObservation;
import ca.vinaitsolution.pci.laboratoire.doublure.LaboratoireMemoire;
import ca.vinaitsolution.pci.laboratoire.infrastructure.publication.adaptateur.CataloguesLaboratoireAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Catalogues désignés par le tenant (ST-01 bis), publiés aux autres modules en types neutres. */
class CataloguesLaboratoireAdaptateurTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final LaboratoireMemoire parametres = new LaboratoireMemoire();
    private final CataloguesLaboratoireAdaptateur catalogues = new CataloguesLaboratoireAdaptateur(parametres);

    @Test
    void doitPublierLesCataloguesDesignesParLeTenant() {
        // Arrange
        UUID specimens = UUID.randomUUID();
        UUID organismes = UUID.randomUUID();
        parametres.enregistrer(new ParametresLaboratoire(locataire, new ParametresLaboratoire.Designation(
                Optional.of(new CatalogueRef(specimens)), Optional.of(new CatalogueRef(organismes)), CodesObservation.aucun())));

        // Act
        Optional<String> publie = catalogues.catalogueOrganismes(locataire);

        // Assert
        assertThat(publie).contains(organismes.toString());
        assertThat(catalogues.catalogueSpecimens(locataire)).contains(specimens.toString());
    }

    @Test
    void doitNeRienPublierSansDesignation() {
        // Act
        Optional<String> publie = catalogues.catalogueOrganismes(locataire);

        // Assert
        assertThat(publie).isEmpty();
        assertThat(catalogues.catalogueSpecimens(locataire)).isEmpty();
    }
}
