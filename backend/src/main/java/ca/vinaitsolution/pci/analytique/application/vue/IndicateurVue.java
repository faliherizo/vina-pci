package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Indicateur du tenant : définition affichée avec chaque résultat (règle 1). */
public record IndicateurVue(UUID id, String code, Map<String, String> libelles, FormuleVue formule, int version) {

    public IndicateurVue {
        libelles = Map.copyOf(libelles);
    }

    public record FormuleVue(UUID programmeId, List<UUID> etats, String denominateur, Optional<UUID> typeExpositionId,
                             int multiplicateur) {

        public FormuleVue {
            etats = List.copyOf(etats);
        }
    }
}
