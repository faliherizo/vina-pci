package ca.vinaitsolution.pci.soutien.domaine.entite;

import ca.vinaitsolution.pci.soutien.domaine.exception.BilletFerme;
import ca.vinaitsolution.pci.soutien.domaine.exception.FilComplet;
import ca.vinaitsolution.pci.soutien.domaine.exception.TransitionInvalide;
import ca.vinaitsolution.pci.soutien.domaine.politique.PolitiqueRetardBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Jalons;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Message;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Signalement;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Suivi;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Billet de soutien (ST-68, ADR 0060) : signalement immuable, suivi selon l'annexe 5, fil de messages. Immuable : chaque
 * opération rend un nouveau billet. Un billet fermé ne change plus.
 */
public record Billet(BilletId id, Signalement signalement, Suivi suivi, List<Message> messages) {

    /** Borne du fil : le détail d'un billet reste une lecture bornée (pagination inutile). */
    public static final int MESSAGES_MAXIMUM = 200;

    public Billet {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(signalement, "signalement");
        Objects.requireNonNull(suivi, "suivi");
        messages = List.copyOf(messages);
    }

    /** Billet nouvellement signalé, sans réponse. */
    public static Billet ouvrir(BilletId id, Signalement signalement, Priorite priorite, Echeances echeances) {
        return new Billet(id, signalement, new Suivi(priorite, echeances, StatutBillet.NOUVEAU, Jalons.AUCUN), List.of());
    }

    /** Réponse du demandeur : un billet en attente de lui ou résolu revient « pris en charge ». */
    public Billet repondreDemandeur(Message message) {
        exigerAuteur(message, Auteur.DEMANDEUR);
        refuserSiFerme();
        boolean reprend = suivi.statut() == StatutBillet.EN_ATTENTE_DEMANDEUR || suivi.statut() == StatutBillet.RESOLU;
        Suivi repris = reprend ? suivi.avec(StatutBillet.PRIS_EN_CHARGE, suivi.jalons().rouvert()) : suivi;
        return new Billet(id, signalement, repris, ajouter(message));
    }

    /** Réponse du soutien : la première vaut prise en charge ; « attendre » met le billet en attente du demandeur. */
    public Billet repondreEditeur(Message message, boolean attendreDemandeur) {
        exigerAuteur(message, Auteur.EDITEUR);
        refuserSiFerme();
        StatutBillet statut = attendreDemandeur ? StatutBillet.EN_ATTENTE_DEMANDEUR : StatutBillet.PRIS_EN_CHARGE;
        Jalons jalons = suivi.jalons().prisEnCharge(message.envoyeLe()).rouvert();
        return new Billet(id, signalement, suivi.avec(statut, jalons), ajouter(message));
    }

    /** Nouvelle priorité et échéances recalculées depuis la création (annexe 5). */
    public Billet reclasser(Priorite priorite, Echeances echeances) {
        refuserSiFerme();
        return new Billet(id, signalement, new Suivi(priorite, echeances, suivi.statut(), suivi.jalons()), messages);
    }

    public Billet resoudre(Instant le) {
        if (!suivi.statut().estOuvert()) {
            throw new TransitionInvalide();
        }
        return new Billet(id, signalement, suivi.avec(StatutBillet.RESOLU, suivi.jalons().resolu(le)), messages);
    }

    public Billet fermer(Instant le) {
        if (suivi.statut() == StatutBillet.FERME) {
            throw new TransitionInvalide();
        }
        return new Billet(id, signalement, suivi.avec(StatutBillet.FERME, suivi.jalons().prisEnCharge(le)), messages);
    }

    public boolean estEnRetard(Instant maintenant) {
        return PolitiqueRetardBillet.estEnRetard(suivi, maintenant);
    }

    private void refuserSiFerme() {
        if (suivi.statut() == StatutBillet.FERME) {
            throw new BilletFerme();
        }
    }

    private static void exigerAuteur(Message message, Auteur attendu) {
        if (message.auteur() != attendu) {
            throw new IllegalArgumentException("Auteur inattendu : " + message.auteur());
        }
    }

    private List<Message> ajouter(Message message) {
        if (messages.size() >= MESSAGES_MAXIMUM) {
            throw new FilComplet();
        }
        List<Message> fil = new ArrayList<>(messages);
        fil.add(message);
        return fil;
    }
}
