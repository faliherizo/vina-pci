package ca.vinaitsolution.pci.notification.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.notification.application.commande.MarquerAvisLuCommande;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.exception.AvisIntrouvable;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.port.LecturesAvisRepository;

import java.util.Set;

/** Marque un avis comme lu pour son lecteur ; un avis qu'il ne peut pas voir est introuvable (ST-32, R-3 et R-4). */
public class MarquerAvisLuGestionnaire {

    private final AvisRepository avis;
    private final LecturesAvisRepository lectures;
    private final ResolutionPermissions permissions;
    private final Horloge horloge;

    public MarquerAvisLuGestionnaire(AvisRepository avis, LecturesAvisRepository lectures, ResolutionPermissions permissions,
                                     Horloge horloge) {
        this.avis = avis;
        this.lectures = lectures;
        this.permissions = permissions;
        this.horloge = horloge;
    }

    public void traiter(MarquerAvisLuCommande commande) {
        Set<String> accordees = permissions.permissions(commande.locataire(), commande.lecteur().sujet()).toutesPortees();
        Avis lu = avis.trouver(commande.locataire(), commande.avis()).filter(trouve -> trouve.estVisibleAvec(accordees))
                .orElseThrow(AvisIntrouvable::new);
        lectures.marquerLu(commande.locataire(), commande.lecteur(), lu.id(), horloge.maintenant());
    }
}
