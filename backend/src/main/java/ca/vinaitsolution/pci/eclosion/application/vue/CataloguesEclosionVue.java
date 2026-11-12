package ca.vinaitsolution.pci.eclosion.application.vue;

import java.util.Optional;
import java.util.UUID;

/** Catalogues désignés par le tenant (ADR 0005) : catégories, agents, mesures, programmes. */
public record CataloguesEclosionVue(Optional<UUID> categories, Optional<UUID> agents, Optional<UUID> mesures,
                                    Optional<UUID> programmes) {
}
