package ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.ConsultationCaptureJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : consultations d'une capture par l'éditeur, les 50 plus récentes (vue bornée). */
public interface ConsultationCaptureDepot extends JpaRepository<ConsultationCaptureJpa, UUID> {

    List<ConsultationCaptureJpa> findTop50ByLocataireIdAndBilletIdOrderByConsulteeLeDesc(UUID locataireId, UUID billetId);
}
