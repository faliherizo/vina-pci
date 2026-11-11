package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PermissionPrecaution;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Contexte d'une précaution (ST-04, règle 6 et CA-4) : patient du tenant, installation active et portée de l'utilisateur. */
public class ContextePrecautionGestionnaire {

    static final String INSTALLATION_REQUISE = "precaution.installation-requise";
    static final String INSTALLATION_INCONNUE = "precaution.installation-inconnue";

    private final RepertoirePatients patients;
    private final RepertoireInstallations installations;
    private final PorteeUtilisateur portee;

    public ContextePrecautionGestionnaire(RepertoirePatients patients, RepertoireInstallations installations,
                                          PorteeUtilisateur portee) {
        this.patients = patients;
        this.installations = installations;
        this.portee = portee;
    }

    public void exigerPatient(LocataireId locataire, UUID patient) {
        if (!patients.existe(locataire, patient.toString())) {
            throw new PatientInconnu();
        }
    }

    /** Erreur sur {@code installationId} : absente, inconnue du tenant, inactive ou hors de la portée de gestion. */
    public Optional<ErreurChamp> erreurInstallation(LocataireId locataire, Optional<UUID> installation) {
        if (installation.isEmpty()) {
            return Optional.of(new ErreurChamp("installationId", INSTALLATION_REQUISE));
        }
        boolean estAdmise = installations.installation(locataire, installation.get().toString())
                .filter(InstallationVue::estActive).isPresent() && estVisible(installation.get(), PermissionPrecaution.GERER);
        return estAdmise ? Optional.empty() : Optional.of(new ErreurChamp("installationId", INSTALLATION_INCONNUE));
    }

    public boolean estVisible(UUID installation, PermissionPrecaution permission) {
        return portee.autorise(permission.code(), installation.toString());
    }

    /** Installations où la permission vaut ; vide : tout le tenant. */
    public Optional<Set<InstallationRef>> visibles(PermissionPrecaution permission) {
        return portee.installationsAutorisees(permission.code())
                .map(autorisees -> autorisees.stream().map(InstallationRef::new).collect(Collectors.toUnmodifiableSet()));
    }
}
