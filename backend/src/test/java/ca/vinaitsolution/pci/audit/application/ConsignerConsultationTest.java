package ca.vinaitsolution.pci.audit.application;

import ca.vinaitsolution.pci.audit.application.commande.ConsignerConsultationCommande;
import ca.vinaitsolution.pci.audit.application.commande.gestionnaire.ConsignerConsultationGestionnaire;
import ca.vinaitsolution.pci.audit.domaine.evenement.ConsultationConsignee;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.audit.domaine.valeur.NatureConsultation;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** Consignation d'une consultation sensible : la preuve est ajoutée au journal, puis annoncée pour la détection d'accès anormal. */
class ConsignerConsultationTest {

    private static final LocataireId TENANT = new LocataireId(UUID.fromString("00000000-0000-4000-8000-000000000001"));
    private static final UUID PATIENT = UUID.fromString("00000000-0000-4000-8000-0000000000a1");

    @Test
    void doitAnnoncerLaConsultationConsignee() {
        // Arrange
        List<EvenementDomaine> publies = new ArrayList<>();
        Horloge horloge = new Horloge() {
            @Override
            public Instant maintenant() {
                return Instant.parse("2026-12-22T10:00:00Z");
            }

            @Override
            public LocalDate aujourdhui() {
                return LocalDate.parse("2026-12-22");
            }
        };
        ConsignerConsultationGestionnaire consignation = new ConsignerConsultationGestionnaire(mock(ConsultationSensibleRepository.class),
                UUID::randomUUID, horloge, publies::add);

        // Act
        consignation.traiter(new ConsignerConsultationCommande(TENANT, new Acteur("analyste"), new ConsignerConsultationCommande.Objet(
                NatureConsultation.EXPORT_NOMINATIF, PATIENT, UUID.randomUUID()), Optional.of("Enquête")));

        // Assert
        assertThat(publies).containsExactly(new ConsultationConsignee(TENANT, "analyste", "EXPORT_NOMINATIF", PATIENT));
    }
}
