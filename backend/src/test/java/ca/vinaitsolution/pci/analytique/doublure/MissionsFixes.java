package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.port.TypesInstallation;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Structure du tenant fixée par le test (ST-36) : installations et leur type (mission), types du catalogue désigné, unités et leur
 * clientèle (ST-36 b). Le jour reçu par
 * {@link #lister} est consigné pour les assertions.
 */
public final class MissionsFixes implements InstallationLecture, TypesInstallation {

    private final List<InstallationVue> installations = new ArrayList<>();
    private final List<TypeInstallationVue> types = new ArrayList<>();
    private final List<LocalDate> jours = new ArrayList<>();
    private final List<UniteVue> unites = new ArrayList<>();

    /** Une mission du catalogue désigné, libellée en français et en anglais. */
    public UUID mission(String code, String libelleFr, String libelleEn) {
        UUID id = UUID.randomUUID();
        types.add(new TypeInstallationVue(id, code, Map.of("fr-CA", libelleFr, "en-CA", libelleEn), true));
        return id;
    }

    /** Une installation active du tenant, de ce type (vide : sans type). */
    public void installation(UUID id, Optional<UUID> type) {
        installations.add(new InstallationVue(id, "I-" + installations.size(), "Installation", LocalDate.parse("2020-01-01"),
                Optional.empty(), true, type));
    }

    /** ST-36 b : une unité de l'installation, rangée dans cette clientèle (vide : sans clientèle). */
    public UUID unite(UUID installation, String code, Optional<UUID> clientele) {
        UUID id = UUID.randomUUID();
        unites.add(new UniteVue(id, installation, code, "Unité " + code, clientele));
        return id;
    }

    public List<LocalDate> jours() {
        return List.copyOf(jours);
    }

    @Override
    public List<InstallationVue> lister(LocataireId locataire, LocalDate aujourdhui) {
        jours.add(aujourdhui);
        return List.copyOf(installations);
    }

    @Override
    public Optional<InstallationVue> parIdentifiant(LocataireId locataire, InstallationId id, LocalDate aujourdhui) {
        return Optional.empty();
    }

    @Override
    public List<UniteVue> unites(LocataireId locataire, InstallationId installation) {
        return unites.stream().filter(unite -> unite.installationId().equals(installation.valeur())).toList();
    }

    @Override
    public List<UniteVue> unites(LocataireId locataire, InstallationVue installation) {
        return unites(locataire, new InstallationId(installation.id()));
    }

    @Override
    public List<TypeInstallationVue> types(LocataireId locataire) {
        return List.copyOf(types);
    }
}
