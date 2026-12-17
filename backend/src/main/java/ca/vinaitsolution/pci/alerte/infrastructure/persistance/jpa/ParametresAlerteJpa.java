package ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

/** Entité JPA de {@code alerte.parametres} : une ligne par tenant, clé = tenant. */
@Entity
@Table(schema = "alerte", name = "parametres")
public class ParametresAlerteJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "catalogue_agents_id")
    private UUID catalogueAgentsId;

    @Column(name = "catalogue_motifs_fin_id")
    private UUID catalogueMotifsFinId;

    protected ParametresAlerteJpa() {
    }

    public ParametresAlerteJpa(UUID locataireId, UUID catalogueAgentsId, UUID catalogueMotifsFinId) {
        this.locataireId = locataireId;
        this.catalogueAgentsId = catalogueAgentsId;
        this.catalogueMotifsFinId = catalogueMotifsFinId;
    }

    public UUID catalogueAgentsId() {
        return catalogueAgentsId;
    }

    public UUID catalogueMotifsFinId() {
        return catalogueMotifsFinId;
    }
}
