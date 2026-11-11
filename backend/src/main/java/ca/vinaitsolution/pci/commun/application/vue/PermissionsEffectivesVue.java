package ca.vinaitsolution.pci.commun.application.vue;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Permissions d'un utilisateur pour la requête en cours (MT-07, ADR 0007) : celles détenues sur tout le tenant, et celles
 * détenues seulement sur certaines installations.
 */
public record PermissionsEffectivesVue(Set<String> toutLeTenant, Map<String, Set<UUID>> parInstallation) {

    public PermissionsEffectivesVue {
        toutLeTenant = Set.copyOf(toutLeTenant);
        parInstallation = Map.copyOf(parInstallation);
    }

    public static PermissionsEffectivesVue aucune() {
        return new PermissionsEffectivesVue(Set.of(), Map.of());
    }

    /** Permissions accordées, quelle que soit la portée : autorisent l'appel de la route. */
    public Set<String> toutesPortees() {
        return Stream.concat(toutLeTenant.stream(), parInstallation.keySet().stream()).collect(Collectors.toSet());
    }

    /** Vide : la permission vaut pour tout le tenant ; sinon, les seules installations où elle vaut. */
    public Optional<Set<UUID>> installationsAutorisees(String permission) {
        return toutLeTenant.contains(permission) ? Optional.empty()
                : Optional.of(parInstallation.getOrDefault(permission, Set.of()));
    }
}
