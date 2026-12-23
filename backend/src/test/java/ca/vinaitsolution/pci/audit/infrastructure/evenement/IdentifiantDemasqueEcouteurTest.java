package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.evenement.IdentifiantDemasque;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Démasquage d'un identifiant (ADR 0006) : la consultation est consignée avec l'acteur, le patient, l'identifiant et le motif. */
class IdentifiantDemasqueEcouteurTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID PATIENT = UUID.fromString("00000000-0000-4000-8000-0000000000a1");
    private static final UUID IDENTIFIANT = UUID.fromString("00000000-0000-4000-8000-0000000000b1");

    @Test
    void doitConsignerLeDemasquage() {
        // Arrange
        ConsignerConsultationGestionnaire consignation = mock(ConsignerConsultationGestionnaire.class);
        IdentifiantDemasqueEcouteur ecouteur = new IdentifiantDemasqueEcouteur(consignation);

        // Act
        ecouteur.consigner(new IdentifiantDemasque(TENANT, new Acteur("infirmiere"), PATIENT, IDENTIFIANT, Optional.of("Soins")));

        // Assert
        verify(consignation).traiter(new ConsignerConsultationCommande(TENANT, new Acteur("infirmiere"), new ConsignerConsultationCommande.Objet(
                NatureConsultation.DEMASQUAGE_IDENTIFIANT, PATIENT, IDENTIFIANT), Optional.of("Soins")));
    }
}
