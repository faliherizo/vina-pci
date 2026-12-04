package ca.vinaitsolution.pci.organisation.application.vue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Catalogues désignés (ou aucun) — types d'installation, clientèles des unités (ST-36 b) — et catalogues du tenant parmi lesquels choisir. */
public record ParametresOrganisationVue(Optional<UUID> catalogueTypesInstallationId, Optional<UUID> catalogueClientelesId,
                                        List<CatalogueDisponibleVue> catalogues) {

    public ParametresOrganisationVue {
        catalogues = List.copyOf(catalogues);
    }
}
