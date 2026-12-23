package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des événements, exécuté contre la doublure et contre Spring Data JPA (LSP, ADR 0009). */
public interface EvenementRepositoryContrat {

    EvenementRepository evenements();

    EvenementLecture lecture();

    static EvenementPatient evenement(LocataireId locataire, UUID patient, String moment) {
        return new EvenementPatient(new EvenementId(UUID.randomUUID()), locataire, new EvenementPatient.Contexte(new PatientRef(patient),
                new FormulaireRef(UUID.randomUUID(), 2), new InstallationRef(UUID.randomUUID()), LocalDateTime.parse(moment)),
                Map.of("note", "Écoulement"), new Signature(new Acteur("conseillere-1"), Instant.parse("2026-11-12T13:00:00Z")));
    }

    @Test
    default void doitLireLesEvenementsDuPatientDuPlusRecentAuPlusAncien() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        evenements().ajouter(evenement(locataire, patient, "2026-11-01T08:00"));
        evenements().ajouter(evenement(locataire, patient, "2026-11-05T08:00"));
        evenements().ajouter(evenement(locataire, UUID.randomUUID(), "2026-11-06T08:00"));

        // Act
        Page<EvenementVue> page = lecture().duPatient(locataire, patient.toString(), new Pagination(1, 10));

        // Assert
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).extracting(EvenementVue::moment).containsExactly(LocalDateTime.parse("2026-11-05T08:00"),
                LocalDateTime.parse("2026-11-01T08:00"));
        assertThat(page.elements().get(0)).satisfies(vue -> {
            assertThat(vue.version()).isEqualTo(2);
            assertThat(vue.valeurs()).containsEntry("note", "Écoulement");
            assertThat(vue.declaration().par()).isEqualTo("conseillere-1");
            assertThat(vue.declaration().le()).isNotNull();
            assertThat(vue.id()).isNotNull();
        });
        assertThat(lecture().duPatient(new LocataireId(UUID.randomUUID()), patient.toString(), new Pagination(1, 10)).total()).isZero();
    }
}
