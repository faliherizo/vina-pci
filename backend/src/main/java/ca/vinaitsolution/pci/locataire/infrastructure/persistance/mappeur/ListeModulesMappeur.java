package ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/** Codes de modules (minuscules seulement) ↔ tableau trié, forme échangée avec la colonne {@code modules_inactifs}. */
public final class ListeModulesMappeur {

    private ListeModulesMappeur() {
    }

    /** Tableau stocké → codes ; un tableau vide donne un ensemble vide. */
    public static Set<String> codes(String[] tableau) {
        return Arrays.stream(tableau).filter(code -> !code.isBlank()).collect(Collectors.toUnmodifiableSet());
    }

    /** Codes → tableau trié (stockage stable). */
    public static String[] tableau(Collection<String> codes) {
        return codes.stream().sorted().toArray(String[]::new);
    }
}
