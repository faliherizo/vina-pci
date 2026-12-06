package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.RepertoireInstallations;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Doublures des ports voisins du module precaution : patients, installations, catalogues et portée de l'utilisateur. */
public final class VoisinsPrecautionFixes implements RepertoirePatients, RepertoireInstallations, ValeursCatalogue,
        PorteeUtilisateur {

    private final Set<String> patients = new HashSet<>();
    private final Map<String, InstallationVue> installations = new HashMap<>();
    private final List<CatalogueVue> catalogues = new ArrayList<>();
    private final Map<String, List<ValeurCatalogueVue>> valeurs = new HashMap<>();
    private final Map<String, UUID> correspondances = new HashMap<>();
    private Optional<Set<UUID>> portee = Optional.empty();

    public void patient(UUID id) {
        patients.add(id.toString());
    }

    public void installation(UUID id, boolean active) {
        installations.put(id.toString(), new InstallationVue(id, "HULL", "Hôpital de Hull", LocalDate.parse("2020-01-01"),
                Optional.empty(), active, Optional.empty()));
    }

    /** Installation de ce code (ST-48 : reprise par le code de l'installation). */
    public void installation(UUID id, String code, boolean active) {
        installations.put(id.toString(), new InstallationVue(id, code, "Installation " + code, LocalDate.parse("2020-01-01"),
                Optional.empty(), active, Optional.empty()));
    }

    /** Correspondance (MT-04) d'un code du système source vers une valeur du catalogue. */
    public void correspondance(UUID catalogue, String systeme, String code, UUID valeur) {
        correspondances.put(catalogue + "|" + systeme + "|" + code, valeur);
    }

    public UUID catalogue(String code) {
        UUID id = UUID.randomUUID();
        catalogues.add(new CatalogueVue(id, code, Map.of("fr-CA", code)));
        valeurs.put(id.toString(), new ArrayList<>());
        return id;
    }

    public void valeur(UUID catalogue, UUID valeur, boolean enVigueur) {
        valeurs.get(catalogue.toString()).add(new ValeurCatalogueVue(valeur, catalogue, "V-" + valeur, Map.of("fr-CA", "Valeur"),
                1, LocalDate.parse("2020-01-01"), Optional.empty(), enVigueur, false));
    }

    public void limiterA(UUID... installationsAutorisees) {
        portee = Optional.of(Set.of(installationsAutorisees));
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
        throw new UnsupportedOperationException("hors du périmètre du module precaution");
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
    public List<CatalogueVue> catalogues(LocataireId locataire) {
        return List.copyOf(catalogues);
    }

    @Override
    public Optional<CatalogueVue> catalogue(LocataireId locataire, String catalogueId) {
        return catalogues.stream().filter(catalogue -> catalogue.id().toString().equals(catalogueId)).findFirst();
    }

    @Override
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String catalogueId) {
        return List.copyOf(valeurs.getOrDefault(catalogueId, List.of()));
    }

    @Override
    public Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, String catalogueId, String systemeSource,
                                                 String codeSource) {
        return Optional.ofNullable(correspondances.get(catalogueId + "|" + systemeSource + "|" + codeSource))
                .map(valeur -> new ValeurCatalogueVue(valeur, UUID.fromString(catalogueId), codeSource, Map.of("fr-CA", codeSource), 1,
                        LocalDate.parse("2020-01-01"), Optional.empty(), true, false));
    }

    @Override
    public Optional<Set<UUID>> installationsAutorisees(String permission) {
        return portee;
    }
}
