package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;

/** La doublure des paramètres respecte le contrat de l'adaptateur (ST-32). */
class ParametresNotificationMemoireTest implements ParametresNotificationContrat {

    private final ParametresNotificationMemoire memoire = new ParametresNotificationMemoire();

    @Override
    public ParametresNotificationRepository parametres() {
        return memoire;
    }
}
