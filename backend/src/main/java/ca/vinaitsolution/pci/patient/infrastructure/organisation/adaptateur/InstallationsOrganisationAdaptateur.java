package ca.vinaitsolution.pci.patient.infrastructure.organisation.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.patient.application.port.InstallationsPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.InstallationRef;
import org.springframework.stereotype.Component;

/** Couche anticorruption : le port publié du module organisation, réduit à ce dont le module patient a besoin. */
@Component
public class InstallationsOrganisationAdaptateur implements InstallationsPatient {

    private final RepertoireInstallations repertoire;

    public InstallationsOrganisationAdaptateur(RepertoireInstallations repertoire) {
        this.repertoire = repertoire;
    }

    @Override
    public boolean estActive(LocataireId locataire, InstallationRef installation) {
        return repertoire.installation(locataire, installation.valeur().toString())
                .map(InstallationVue::estActive).orElse(false);
    }
}
