package ca.vinaitsolution.pci.organisation.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;

import java.util.Optional;

/** Port publié aux autres modules : une installation du tenant, son état d'activité évalué aujourd'hui. */
public interface RepertoireInstallations {

    /** Vide si l'identifiant (UUID textuel) ne désigne aucune installation du tenant. */
    Optional<InstallationVue> installation(LocataireId locataire, String installationId);
}
