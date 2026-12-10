package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.soutien.domaine.service.CalculEcheances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Message;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TexteMessage;

import java.time.Instant;

/** Service auxiliaire des gestionnaires du soutien (ADR 0052) : horloge, identifiants et échéances injectés. */
public record OutilsSoutienGestionnaire(Horloge horloge, GenerateurIdentifiant identifiants, CalculEcheances calcul) {

    public Instant maintenant() {
        return horloge.maintenant();
    }

    public Message message(Auteur auteur, String texte) {
        return new Message(identifiants.nouveau(), auteur, new TexteMessage(texte), horloge.maintenant());
    }

    public Echeances echeances(Priorite priorite, Instant depuis) {
        return calcul.calculer(priorite, depuis);
    }
}
