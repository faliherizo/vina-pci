package ca.vinaitsolution.pci.notification.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.notification.application.commande.PreparerNotificationsCommande;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;

/** Émet l'avis d'un événement pour tout le tenant (ST-32, R-1), dans la transaction de l'événement. */
public class EmettreAvisGestionnaire {

    private final AvisRepository avis;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public EmettreAvisGestionnaire(AvisRepository avis, GenerateurIdentifiant generateur, Horloge horloge) {
        this.avis = avis;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public AvisId traiter(PreparerNotificationsCommande commande) {
        AvisId id = new AvisId(generateur.nouveau());
        avis.ajouter(new Avis(commande.locataire(), id, TypeNotification.valueOf(commande.type()), horloge.maintenant()));
        return id;
    }
}
