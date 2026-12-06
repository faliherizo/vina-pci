package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Patients, installations et portée de l'utilisateur, fixés par le test (ST-02). */
public final class VoisinsCasFixes implements RepertoirePatients, RepertoireInstallations, PorteeUtilisateur {

    private final Set<String> patients = new HashSet<>();
    private final Map<String, InstallationVue> installations = new HashMap<>();
    private Optional<Set<UUID>> autorisees = Optional.empty();

    public UUID patient() {
        UUID id = UUID.randomUUID();
        patients.add(id.toString());
        return id;
    }

    public void installation(UUID id, boolean estActive) {
        installations.put(id.toString(), new InstallationVue(id, "I", "Installation", LocalDate.parse("2020-01-01"),
                Optional.empty(), estActive, Optional.empty()));
    }

    /** Installation de ce code, ouverte du premier jour au dernier (exclu) s'il y en a un (ST-49 : reprise par code). */
    public void installation(UUID id, String code, LocalDate activeDu, Optional<LocalDate> activeAu) {
        installations.put(id.toString(), new InstallationVue(id, code, "Installation " + code, activeDu, activeAu, activeAu.isEmpty(),
                Optional.empty()));
    }

    /** Patient connu de ce tenant (ST-49). */
    public void patient(UUID id) {
        patients.add(id.toString());
    }

    /** Portée limitée à ces installations ; jamais appelée : tout le tenant. */
    public void limiterA(Set<UUID> installationsAutorisees) {
        autorisees = Optional.of(Set.copyOf(installationsAutorisees));
    }

    @Override
    public boolean existe(LocataireId locataire, String patientId) {
        return patients.contains(patientId);
    }

    @Override
    public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
        return List.of();
    }

    @Override
    public String inscrire(LocataireId locataire, PatientSourceVue patient) {
        throw new UnsupportedOperationException("hors du périmètre de la surveillance");
    }

    @Override
    public Optional<InstallationVue> installationDeCode(LocataireId locataire, String code) {
        return installations.values().stream().filter(installation -> installation.code().equals(code)).findFirst();
    }

    @Override
    public Optional<InstallationVue> installation(LocataireId locataire, String installationId) {
        return Optional.ofNullable(installations.get(installationId));
    }

    @Override
    public Optional<UniteVue> unite(LocataireId locataire, String installationId, String codeUnite) {
        return Optional.empty();
    }

    @Override
    public Optional<Set<UUID>> installationsAutorisees(String permission) {
        return autorisees;
    }
}
