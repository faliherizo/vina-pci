package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Définition et toutes ses versions (la dernière est le brouillon s'il existe). */
public record DefinitionVue(UUID id, String code, Map<String, String> libelles, UUID programmeId, List<VersionVue> versions) {

    public DefinitionVue {
        libelles = Map.copyOf(libelles);
        versions = List.copyOf(versions);
    }

    /** {@code effetDu} et {@code approbateur} absents pour un brouillon. */
    public record VersionVue(int numero, List<CritereSaisiVue> criteres, String auteur, Optional<LocalDate> effetDu,
                             Optional<String> approbateur) {

        public VersionVue {
            criteres = List.copyOf(criteres);
        }
    }
}
