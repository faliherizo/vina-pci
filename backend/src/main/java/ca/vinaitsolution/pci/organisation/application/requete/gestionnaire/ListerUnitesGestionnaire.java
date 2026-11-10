package ca.vinaitsolution.pci.organisation.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.requete.ListerUnitesRequete;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.exception.InstallationIntrouvable;

import java.util.List;

/** Unités d'une installation ; une installation d'un autre tenant répond 404, pas une liste vide (CA-6). */
public class ListerUnitesGestionnaire {

    private final InstallationLecture installations;
    private final Horloge horloge;

    public ListerUnitesGestionnaire(InstallationLecture installations, Horloge horloge) {
        this.installations = installations;
        this.horloge = horloge;
    }

    @ReferentielBorne
    public List<UniteVue> traiter(ListerUnitesRequete requete) {
        installations.parIdentifiant(requete.locataire(), requete.installation(), horloge.aujourdhui())
                .orElseThrow(InstallationIntrouvable::new);
        return installations.unites(requete.locataire(), requete.installation());
    }
}
