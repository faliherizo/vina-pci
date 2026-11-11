package ca.vinaitsolution.pci.organisation.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.requete.ListerInstallationsRequete;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PermissionOrganisation;

import java.util.List;

public class ListerInstallationsGestionnaire {

    private final InstallationLecture installations;
    private final Horloge horloge;
    private final PorteeUtilisateur portee;

    public ListerInstallationsGestionnaire(InstallationLecture installations, Horloge horloge, PorteeUtilisateur portee) {
        this.installations = installations;
        this.horloge = horloge;
        this.portee = portee;
    }

    @ReferentielBorne
    public List<InstallationVue> traiter(ListerInstallationsRequete requete) {
        return installations.lister(requete.locataire(), horloge.aujourdhui()).stream()
                .filter(installation -> portee.autorise(PermissionOrganisation.LIRE.code(), installation.id().toString()))
                .toList();
    }
}
