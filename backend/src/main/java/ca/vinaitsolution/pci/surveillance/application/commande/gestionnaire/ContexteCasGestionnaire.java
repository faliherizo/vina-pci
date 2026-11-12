package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Contexte d'un cas (ST-02, CA-3 et règle 9) : patient du tenant, installation active, et portée de l'utilisateur. Un cas hors de
 * la portée répond comme un cas absent (404) ; un cas sans installation n'est visible que d'une portée sur tout le tenant.
 */
public class ContexteCasGestionnaire {

    private final CasRepository cas;
    private final RepertoirePatients patients;
    private final RepertoireInstallations installations;
    private final PorteeUtilisateur portee;

    public ContexteCasGestionnaire(CasRepository cas, RepertoirePatients patients, RepertoireInstallations installations,
                                   PorteeUtilisateur portee) {
        this.cas = cas;
        this.patients = patients;
        this.installations = installations;
        this.portee = portee;
    }

    public void exigerPatient(LocataireId locataire, UUID patient) {
        if (!patients.existe(locataire, patient.toString())) {
            throw new PatientInconnu();
        }
    }

    /** Installation active du tenant où la permission vaut pour l'utilisateur. */
    public boolean estAdmise(LocataireId locataire, UUID installation, PermissionSurveillance permission) {
        return installations.installation(locataire, installation.toString()).filter(InstallationVue::estActive).isPresent()
                && portee.autorise(permission.code(), installation.toString());
    }

    public Cas chargerVisible(LocataireId locataire, UUID id, PermissionSurveillance permission) {
        return cas.charger(locataire, new CasId(id))
                .filter(trouve -> estVisible(trouve.constat().installation(), permission))
                .orElseThrow(CasIntrouvable::new);
    }

    public boolean estVisible(Optional<InstallationRef> installation, PermissionSurveillance permission) {
        Optional<Set<UUID>> autorisees = portee.installationsAutorisees(permission.code());
        return autorisees.isEmpty() || installation.filter(lieu -> autorisees.get().contains(lieu.valeur())).isPresent();
    }

    public CasRepository depot() {
        return cas;
    }
}
