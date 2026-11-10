package ca.vinaitsolution.pci.organisation.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.requete.ListerInstallationsRequete;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;

import java.util.List;

public class ListerInstallationsGestionnaire {

    private final InstallationLecture installations;
    private final Horloge horloge;

    public ListerInstallationsGestionnaire(InstallationLecture installations, Horloge horloge) {
        this.installations = installations;
        this.horloge = horloge;
    }

    @ReferentielBorne
    public List<InstallationVue> traiter(ListerInstallationsRequete requete) {
        return installations.lister(requete.locataire(), horloge.aujourdhui());
    }
}
