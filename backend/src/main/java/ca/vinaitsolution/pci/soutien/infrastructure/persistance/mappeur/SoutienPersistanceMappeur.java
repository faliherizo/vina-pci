package ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.application.vue.MessageVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.politique.PolitiqueRetardBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CheminEcran;
import ca.vinaitsolution.pci.soutien.domaine.valeur.ContenuBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.DescriptionBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Jalons;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Message;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Signalement;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Suivi;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TexteMessage;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TitreBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.BilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.CaptureBilletJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.ConsultationCaptureJpa;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa.MessageBilletJpa;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Billet ⇄ enregistrements JPA ; vues de lecture, retard évalué à l'instant donné. */
public final class SoutienPersistanceMappeur {

    private SoutienPersistanceMappeur() {
    }

    public static Billet billet(BilletJpa billet, List<MessageBilletJpa> messages) {
        return new Billet(new BilletId(billet.id()), signalement(billet), suivi(billet),
                messages.stream().map(SoutienPersistanceMappeur::message).toList());
    }

    public static ResumeBilletVue resume(BilletJpa billet, Instant maintenant) {
        Suivi suivi = suivi(billet);
        return new ResumeBilletVue(billet.id(), billet.locataireId(), billet.titre(), billet.priorite(), billet.statut(),
                billet.creeLe(), PolitiqueRetardBillet.echeanceCourante(suivi), PolitiqueRetardBillet.estEnRetard(suivi, maintenant),
                Optional.empty());
    }

    public static BilletVue vue(BilletJpa billet, Lectures lectures, Instant maintenant) {
        BilletVue.EcheancesVue echeances = new BilletVue.EcheancesVue(billet.echeancePriseEnCharge(), billet.echeanceResolution(),
                Optional.ofNullable(billet.prisEnChargeLe()), Optional.ofNullable(billet.resoluLe()));
        List<MessageVue> fil = lectures.messages().stream()
                .map(message -> new MessageVue(message.auteur(), message.texte(), message.envoyeLe())).toList();
        List<Instant> consultations = lectures.consultations().stream().map(ConsultationCaptureJpa::consulteeLe).toList();
        return new BilletVue(resume(billet, maintenant), billet.description(), billet.ecran(), billet.demandeur(), echeances,
                billet.aCapture(), fil, consultations);
    }

    public static CaptureStockeeVue capture(CaptureBilletJpa capture) {
        return new CaptureStockeeVue(new LocataireId(capture.locataireId()),
                new CaptureChiffree(capture.contenu(), TypeCapture.valueOf(capture.typeCapture())));
    }

    private static Signalement signalement(BilletJpa billet) {
        ContenuBillet contenu = new ContenuBillet(new TitreBillet(billet.titre()), new DescriptionBillet(billet.description()),
                new CheminEcran(billet.ecran()), billet.aCapture());
        return new Signalement(new LocataireId(billet.locataireId()), new Acteur(billet.demandeur()), contenu, billet.creeLe());
    }

    private static Suivi suivi(BilletJpa billet) {
        return new Suivi(Priorite.valueOf(billet.priorite()),
                new Echeances(billet.echeancePriseEnCharge(), billet.echeanceResolution()), StatutBillet.valueOf(billet.statut()),
                new Jalons(Optional.ofNullable(billet.prisEnChargeLe()), Optional.ofNullable(billet.resoluLe())));
    }

    private static Message message(MessageBilletJpa message) {
        return new Message(message.id(), Auteur.valueOf(message.auteur()), new TexteMessage(message.texte()), message.envoyeLe());
    }

    /** Fil et consultations de la capture d'un billet, lus avec lui. */
    public record Lectures(List<MessageBilletJpa> messages, List<ConsultationCaptureJpa> consultations) {
    }
}
