package ca.vinaitsolution.pci.organisation.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Implémente le port publié aux autres modules ; « active » s'évalue au jour de l'horloge de la plateforme. */
@Component
public class RepertoireInstallationsAdaptateur implements RepertoireInstallations {

    private final InstallationLecture installations;
    private final Horloge horloge;

    public RepertoireInstallationsAdaptateur(InstallationLecture installations, Horloge horloge) {
        this.installations = installations;
        this.horloge = horloge;
    }

    @Override
    public Optional<InstallationVue> installation(LocataireId locataire, String installationId) {
        return installations.parIdentifiant(locataire, new InstallationId(UUID.fromString(installationId)),
                horloge.aujourdhui());
    }

    @Override
    public Optional<InstallationVue> installationDeCode(LocataireId locataire, String code) {
        return installations.lister(locataire, horloge.aujourdhui()).stream().filter(installation -> installation.code().equals(code))
                .findFirst();
    }

    @Override
    public Optional<UniteVue> unite(LocataireId locataire, String installationId, String codeUnite) {
        return installations.unites(locataire, new InstallationId(UUID.fromString(installationId))).stream()
                .filter(unite -> unite.code().equals(codeUnite)).findFirst();
    }
}
