package ca.vinaitsolution.pci.soutien.application.vue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Billet en détail (ST-68) : résumé, contenu, échéances, jalons, fil des messages, consultations de la capture par l'éditeur. */
public record BilletVue(ResumeBilletVue resume, String description, String ecran, String demandeur, EcheancesVue echeances,
                        boolean aCapture, List<MessageVue> messages, List<Instant> consultationsCapture) {

    /** Échéances de l'annexe 5 et jalons atteints. */
    public record EcheancesVue(Instant priseEnCharge, Instant resolution, Optional<Instant> prisEnChargeLe, Optional<Instant> resoluLe) {
    }

    public BilletVue {
        messages = List.copyOf(messages);
        consultationsCapture = List.copyOf(consultationsCapture);
    }

    public BilletVue avecCode(String code) {
        return new BilletVue(resume.avecCode(code), description, ecran, demandeur, echeances, aCapture, messages, consultationsCapture);
    }

    @Override
    public String toString() {
        return "BilletVue[" + resume + "]";
    }
}
