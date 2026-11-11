package ca.vinaitsolution.pci.organisation.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.requete.ListerUnitesRequete;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PermissionOrganisation;

import java.util.List;

/** Unités d'une installation ; une installation d'un autre tenant ou hors de la portée de l'utilisateur répond 404 (MT-03 CA-6, MT-07 CA-2). */
public class ListerUnitesGestionnaire {

    private final InstallationLecture installations;
    private final Horloge horloge;
    private final PorteeUtilisateur portee;

    public ListerUnitesGestionnaire(InstallationLecture installations, Horloge horloge, PorteeUtilisateur portee) {
        this.installations = installations;
        this.horloge = horloge;
        this.portee = portee;
    }

    @ReferentielBorne
    public List<UniteVue> traiter(ListerUnitesRequete requete) {
        installations.parIdentifiant(requete.locataire(), requete.installation(), horloge.aujourdhui())
                .filter(installation -> portee.autorise(PermissionOrganisation.LIRE.code(), installation.id().toString()))
                .orElseThrow(InstallationIntrouvable::new);
        return installations.unites(requete.locataire(), requete.installation());
    }
}
