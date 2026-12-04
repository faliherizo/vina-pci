package ca.vinaitsolution.pci.notification.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.critere.CriteresLecteurAvis;
import ca.vinaitsolution.pci.notification.application.port.AvisLecture;
import ca.vinaitsolution.pci.notification.application.requete.CompterAvisNonLusRequete;
import ca.vinaitsolution.pci.notification.application.requete.ListerAvisRequete;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;

import java.util.List;
import java.util.Optional;

/**
 * Avis du lecteur et compteur de non lus (ST-32, R-2 et R-3) : ses permissions, résolues côté serveur à chaque requête (MT-07),
 * fixent les types visibles ; sans aucun type visible, rien n'est lu.
 */
public class ListerAvisGestionnaire {

    private final AvisLecture lecture;
    private final ResolutionPermissions permissions;

    public ListerAvisGestionnaire(AvisLecture lecture, ResolutionPermissions permissions) {
        this.lecture = lecture;
        this.permissions = permissions;
    }

    public Page<AvisVue> traiter(ListerAvisRequete requete) {
        CriteresLecteurAvis lecteur = lecteur(requete.locataire(), requete.lecteur());
        if (lecteur.types().isEmpty()) {
            return new Page<>(List.of(), requete.pagination().page(), requete.pagination().taille(), 0);
        }
        return lecture.avis(requete.locataire(), lecteur, requete.pagination());
    }

    /** Nombre d'avis visibles non lus ; toujours présent. */
    public Optional<Long> compter(CompterAvisNonLusRequete requete) {
        CriteresLecteurAvis lecteur = lecteur(requete.locataire(), requete.lecteur());
        return lecteur.types().isEmpty() ? Optional.of(0L) : lecture.nonLus(requete.locataire(), lecteur);
    }

    private CriteresLecteurAvis lecteur(LocataireId locataire, Acteur acteur) {
        return new CriteresLecteurAvis(acteur, TypeNotification.visibles(permissions.permissions(locataire, acteur.sujet()).toutesPortees()));
    }
}
