package ca.vinaitsolution.pci.patient.infrastructure.publication;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.FusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.FusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur.FusionsPatientsAdaptateur;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Port publié des fusions (A40) : vrai seulement si une fusion a été réalisée, faux si elle était déjà faite ou sans objet. */
class FusionsPatientsAdaptateurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID SURVIVANT = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
    private static final UUID ABSORBE = UUID.fromString("00000000-0000-4000-8000-0000000000a2");
    private static final FusionnerPatientsCommande COMMANDE = new FusionnerPatientsCommande(TENANT, new PatientId(SURVIVANT),
            new PatientId(ABSORBE), new OrigineFusion("SIH"));

    private final FusionnerPatientsGestionnaire gestionnaire = mock(FusionnerPatientsGestionnaire.class);
    private final FusionsPatientsAdaptateur fusions = new FusionsPatientsAdaptateur(gestionnaire);

    @Test
    void doitAnnoncerUneFusionRealisee() {
        // Arrange
        when(gestionnaire.traiter(COMMANDE)).thenReturn(Optional.of(mock(FusionId.class)));

        // Act
        boolean fusionne = fusions.fusionner(TENANT, SURVIVANT.toString(), ABSORBE.toString(), "SIH");

        // Assert
        assertThat(fusionne).isTrue();
    }

    @Test
    void doitAnnoncerQuAucuneFusionNAEteRealisee() {
        // Arrange
        when(gestionnaire.traiter(COMMANDE)).thenReturn(Optional.empty());

        // Act
        boolean fusionne = fusions.fusionner(TENANT, SURVIVANT.toString(), ABSORBE.toString(), "SIH");

        // Assert
        assertThat(fusionne).isFalse();
    }
}
