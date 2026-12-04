package ca.vinaitsolution.pci.organisation.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CatalogueTypesId;

import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres de structure propres au tenant. Les catalogues des types d'installation et des clientèles d'unités (ST-36 b) ne sont
 * jamais nommés par le logiciel : le tenant désigne lui-même lesquels de ses catalogues jouent ces rôles, ou aucun.
 */
public final class ParametresOrganisation {

    private final LocataireId locataire;
    private Optional<CatalogueTypesId> catalogueTypes;
    private Optional<CatalogueTypesId> catalogueClienteles;

    public ParametresOrganisation(LocataireId locataire, Optional<CatalogueTypesId> catalogueTypes,
                                  Optional<CatalogueTypesId> catalogueClienteles) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.catalogueTypes = Objects.requireNonNull(catalogueTypes, "catalogueTypes");
        this.catalogueClienteles = Objects.requireNonNull(catalogueClienteles, "catalogueClienteles");
    }

    /** Paramètres sans catalogue des clientèles désigné. */
    public ParametresOrganisation(LocataireId locataire, Optional<CatalogueTypesId> catalogueTypes) {
        this(locataire, catalogueTypes, Optional.empty());
    }

    /** Paramètres d'un tenant qui n'a encore rien désigné. */
    public static ParametresOrganisation initiaux(LocataireId locataire) {
        return new ParametresOrganisation(locataire, Optional.empty());
    }

    /** Désigne le catalogue des types d'installation, ou retire la désignation ({@code Optional.empty()}). */
    public void designerCatalogueTypes(Optional<CatalogueTypesId> catalogue) {
        catalogueTypes = Objects.requireNonNull(catalogue, "catalogue");
    }

    /** ST-36 b : désigne le catalogue des clientèles des unités, ou retire la désignation ({@code Optional.empty()}). */
    public void designerCatalogueClienteles(Optional<CatalogueTypesId> catalogue) {
        catalogueClienteles = Objects.requireNonNull(catalogue, "catalogue");
    }

    public Optional<CatalogueTypesId> catalogueClienteles() {
        return catalogueClienteles;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Optional<CatalogueTypesId> catalogueTypes() {
        return catalogueTypes;
    }
}
