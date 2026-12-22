package ca.vinaitsolution.pci.referentiel.api;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.api.controller.DesignationCatalogueController;
import ca.vinaitsolution.pci.referentiel.api.dto.DesignationCatalogueDemande;
import ca.vinaitsolution.pci.referentiel.application.commande.DesignerCatalogueCommande;
import ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire.DesignerCatalogueGestionnaire;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Désignation d'un catalogue pour un rôle : confiée au cas d'utilisation pour le tenant du jeton, réponse 204. */
class DesignationCatalogueControllerTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID CATALOGUE = UUID.fromString("00000000-0000-4000-8000-0000000000c1");

    @Test
    void doitDesignerLeCataloguePourLeTenantDuJeton() {
        // Arrange
        ContexteLocataire contexte = mock(ContexteLocataire.class);
        when(contexte.locataireId()).thenReturn(TENANT);
        DesignerCatalogueGestionnaire designation = mock(DesignerCatalogueGestionnaire.class);
        DesignationCatalogueController controleur = new DesignationCatalogueController(contexte, designation);

        // Act
        ResponseEntity<Void> reponse = controleur.designer(new DesignationCatalogueDemande("sexes", CATALOGUE));

        // Assert
        assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        verify(designation).traiter(new DesignerCatalogueCommande(TENANT, "sexes", Optional.of(CATALOGUE)));
    }
}
