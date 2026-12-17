package ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code organisation.parametre_organisation} (ST-70 c) : une ligne par tenant, créée à la première désignation. */
@Entity
@Table(schema = "organisation", name = "parametre_organisation")
public class ParametresOrganisationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "catalogue_types_installation_id")
    private UUID catalogueTypes;

    @Column(name = "catalogue_clienteles_id")
    private UUID catalogueClienteles;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    protected ParametresOrganisationJpa() {
    }

    public ParametresOrganisationJpa(UUID locataireId) {
        this.locataireId = locataireId;
    }

    public void designer(UUID types, UUID clienteles, Instant maintenant) {
        this.catalogueTypes = types;
        this.catalogueClienteles = clienteles;
        this.modifieLe = maintenant;
    }

    public UUID catalogueTypes() {
        return catalogueTypes;
    }

    public UUID catalogueClienteles() {
        return catalogueClienteles;
    }
}
