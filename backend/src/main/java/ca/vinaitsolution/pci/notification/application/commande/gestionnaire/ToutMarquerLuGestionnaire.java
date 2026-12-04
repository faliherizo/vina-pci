package ca.vinaitsolution.pci.notification.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.notification.application.commande.ToutMarquerLuCommande;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;

/** Tout avis émis jusqu'à maintenant devient lu pour ce lecteur seulement (ST-32, R-3). */
public class ToutMarquerLuGestionnaire {

    private final LecturesAvisRepository lectures;
    private final Horloge horloge;

    public ToutMarquerLuGestionnaire(LecturesAvisRepository lectures, Horloge horloge) {
        this.lectures = lectures;
        this.horloge = horloge;
    }

    public void traiter(ToutMarquerLuCommande commande) {
        lectures.toutMarquerLu(commande.locataire(), commande.lecteur(), horloge.maintenant());
    }
}
