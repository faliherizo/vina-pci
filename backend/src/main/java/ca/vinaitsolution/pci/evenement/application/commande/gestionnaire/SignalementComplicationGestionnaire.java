package ca.vinaitsolution.pci.evenement.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PublicateurEvenements;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.evenement.ComplicationSignalee;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;

/**
 * Signale un événement saisi d'un formulaire désigné (ST-23, règle 3) dans la transaction de la saisie : la notification qui en découle
 * ne peut pas être perdue (H-4).
 */
public class SignalementComplicationGestionnaire {

    private final AlertesComplicationRepository alertes;
    private final PublicateurEvenements publicateur;

    public SignalementComplicationGestionnaire(AlertesComplicationRepository alertes, PublicateurEvenements publicateur) {
        this.alertes = alertes;
        this.publicateur = publicateur;
    }

    public boolean signaler(EvenementPatient evenement) {
        boolean estComplication = alertes.charger(evenement.locataire())
                .declenche(new FormulaireId(evenement.contexte().formulaire().id()));
        if (estComplication) {
            publicateur.publier(new ComplicationSignalee(evenement.locataire(), evenement.id().valeur(),
                    evenement.contexte().formulaire().id(), evenement.contexte().installation().valeur()));
        }
        return estComplication;
    }
}
