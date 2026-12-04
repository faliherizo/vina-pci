package ca.vinaitsolution.pci.notification.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.ParametresNotificationDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.ParametresNotificationJpa;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Paramètres des notifications du tenant (ST-32, R-5) ; aucune ligne : valeurs par défaut. */
@Repository
public class ParametresNotificationRepositoryAdaptateur implements ParametresNotificationRepository {

    private final ParametresNotificationDepot depot;
    private final PorteeLocataire portee;

    public ParametresNotificationRepositoryAdaptateur(ParametresNotificationDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresNotification charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(ligne -> new ParametresNotification(locataire, ligne.courrielActif()))
                .orElseGet(() -> ParametresNotification.parDefaut(locataire));
    }

    @Override
    @Transactional
    public void enregistrer(ParametresNotification parametres) {
        portee.appliquer(parametres.locataire());
        depot.findById(parametres.locataire().valeur()).ifPresentOrElse(ligne -> ligne.definir(parametres.estCourrielActif()),
                () -> depot.save(new ParametresNotificationJpa(parametres.locataire().valeur(), parametres.estCourrielActif())));
    }
}
