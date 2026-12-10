package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.ConsultationCaptureDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.MessageBilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.BilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.ConsultationCaptureJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/** Détail d'un billet (fil et consultations), partagé par les lectures tenant et plateforme ; la portée est déjà posée. */
@Component
public class LectureBilletsAdaptateur {

    private final MessageBilletDepot messages;
    private final ConsultationCaptureDepot consultations;

    public LectureBilletsAdaptateur(MessageBilletDepot messages, ConsultationCaptureDepot consultations) {
        this.messages = messages;
        this.consultations = consultations;
    }

    BilletVue detail(BilletJpa billet, Instant maintenant) {
        List<ConsultationCaptureJpa> recentes = consultations
                .findTop50ByLocataireIdAndBilletIdOrderByConsulteeLeDesc(billet.locataireId(), billet.id()).reversed();
        return SoutienPersistanceMappeur.vue(billet, new SoutienPersistanceMappeur.Lectures(
                messages.findByLocataireIdAndBilletIdOrderByEnvoyeLeAscIdAsc(billet.locataireId(), billet.id()), recentes),
                maintenant);
    }
}
