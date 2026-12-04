package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageAdt;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageFusion;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageHl7;
import ca.vinaitsolution.pci.integration.domaine.valeur.MessageOru;
import ca.vinaitsolution.pci.integration.domaine.valeur.StatutMessage;

/** Aiguille un message analysé vers le traitement de sa famille ; le type scellé rend l'aiguillage exhaustif. */
public class TraitementMessageGestionnaire {

    private final TraitementAdtGestionnaire adt;
    private final TraitementOruGestionnaire oru;
    private final TraitementFusionGestionnaire fusion;

    public TraitementMessageGestionnaire(TraitementAdtGestionnaire adt, TraitementOruGestionnaire oru, TraitementFusionGestionnaire fusion) {
        this.adt = adt;
        this.oru = oru;
        this.fusion = fusion;
    }

    public StatutMessage appliquer(Connecteur connecteur, MessageHl7 message) {
        return switch (message) {
            case MessageAdt admission -> adt.appliquer(connecteur, admission);
            case MessageOru resultat -> oru.appliquer(connecteur, resultat);
            case MessageFusion dossiers -> fusion.appliquer(connecteur, dossiers);
        };
    }
}
