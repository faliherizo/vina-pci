package ca.vinaitsolution.pci.alerte.application.requete.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.requete.ListerAlertesRequete;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PermissionAlerte;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;

import java.util.stream.Collectors;

/** File des alertes des installations visibles (ST-05, CA-1, CA-6), paginée côté serveur. */
public class ListerAlertesGestionnaire {

    private final AlerteLecture lecture;
    private final PorteeUtilisateur portee;

    public ListerAlertesGestionnaire(AlerteLecture lecture, PorteeUtilisateur portee) {
        this.lecture = lecture;
        this.portee = portee;
    }

    public Page<AlerteVue> traiter(ListerAlertesRequete requete) {
        return lecture.alertes(requete.locataire(), new AlerteLecture.FiltreAlertes(
                portee.installationsAutorisees(PermissionAlerte.LIRE.code()).map(installations -> installations.stream()
                        .map(InstallationRef::new).collect(Collectors.toUnmodifiableSet())), requete.estEnAttente()),
                requete.pagination());
    }
}
