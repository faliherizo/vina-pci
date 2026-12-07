package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageActes;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageFusion;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageOru;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageRendezVous;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageSansEffet;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;

/** Aiguille un message analysé vers le traitement de sa famille ; le type scellé rend l'aiguillage exhaustif. */
public class TraitementMessageGestionnaire {

    private final TraitementAdtGestionnaire adt;
    private final TraitementOruGestionnaire oru;
    private final TraitementFusionGestionnaire fusion;
    private final Activites activites;

    /** Traitements de l'activité hors séjour : actes réalisés (ST-46) et rendez-vous annoncés (ST-51). */
    public record Activites(TraitementActesGestionnaire actes, TraitementRendezVousGestionnaire rendezVous) {
    }

    public TraitementMessageGestionnaire(TraitementAdtGestionnaire adt, TraitementOruGestionnaire oru, TraitementFusionGestionnaire fusion,
                                         Activites activites) {
        this.adt = adt;
        this.oru = oru;
        this.fusion = fusion;
        this.activites = activites;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageHl7 message) {
        return switch (message) {
            case MessageAdt admission -> adt.appliquer(connecteur, admission);
            case MessageOru resultat -> oru.appliquer(connecteur, resultat);
            case MessageFusion dossiers -> fusion.appliquer(connecteur, dossiers);
            case MessageActes transmis -> activites.actes().appliquer(connecteur, transmis);
            case MessageRendezVous annonce -> activites.rendezVous().appliquer(connecteur, annonce);
            case MessageSansEffet ignore -> StatutMessage.SANS_EFFET;
        };
    }
}
