package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.analytique.domaine.evenement.ExportNominatifProduit;
import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Export nominatif (CA-6) : une consultation consignée par patient exporté, avec l'acteur, l'export et le motif. */
class ExportNominatifEcouteurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID EXPORT = UUID.fromString("00000000-0000-4000-8000-0000000000e1");
    private static final UUID PREMIER = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
    private static final UUID SECOND = UUID.fromString("00000000-0000-4000-8000-0000000000a2");

    private static ConsignerConsultationCommande consultation(UUID patient) {
        return new ConsignerConsultationCommande(TENANT, new Acteur("analyste"), new ConsignerConsultationCommande.Objet(
                NatureConsultation.EXPORT_NOMINATIF, patient, EXPORT), Optional.of("Enquête"));
    }

    @Test
    void doitConsignerUneConsultationParPatientExporte() {
        // Arrange
        ConsignerConsultationGestionnaire consignation = mock(ConsignerConsultationGestionnaire.class);
        ExportNominatifEcouteur ecouteur = new ExportNominatifEcouteur(consignation);

        // Act
        ecouteur.consigner(new ExportNominatifProduit(TENANT, "analyste", EXPORT, List.of(PREMIER, SECOND), "Enquête"));

        // Assert
        verify(consignation).traiter(consultation(PREMIER));
        verify(consignation).traiter(consultation(SECOND));
    }
}
