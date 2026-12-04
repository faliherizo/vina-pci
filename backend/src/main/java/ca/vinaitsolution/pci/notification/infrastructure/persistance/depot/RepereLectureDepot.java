package ca.vinaitsolution.pci.notification.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.RepereLectureJpa;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repères « tout marquer comme lu » (ST-32). */
public interface RepereLectureDepot extends JpaRepository<RepereLectureJpa, RepereLectureJpa.Cle> {
}
