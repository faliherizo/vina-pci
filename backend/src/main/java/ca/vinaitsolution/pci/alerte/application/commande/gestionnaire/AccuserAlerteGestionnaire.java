package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.AccuserAlerteCommande;
import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PermissionAlerte;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;

/** Accusé de réception d'une alerte (ST-05, CA-3, CA-6) : hors de la portée d'accusé, l'alerte répond comme absente (404). */
public class AccuserAlerteGestionnaire {

    private final AlerteRepository alertes;
    private final PorteeUtilisateur portee;
    private final Horloge horloge;

    public AccuserAlerteGestionnaire(AlerteRepository alertes, PorteeUtilisateur portee, Horloge horloge) {
        this.alertes = alertes;
        this.portee = portee;
        this.horloge = horloge;
    }

    public void traiter(AccuserAlerteCommande commande) {
        Alerte alerte = alertes.charger(commande.locataire(), new AlerteId(commande.alerte()))
                .filter(trouvee -> portee.autorise(PermissionAlerte.ACCUSER.code(),
                        trouvee.mouvement().installation().valeur().toString()))
                .orElseThrow(AlerteIntrouvable::new);
        alerte.accuser(new Signature(commande.auteur(), horloge.maintenant()));
        alertes.mettreAJour(alerte);
    }
}
