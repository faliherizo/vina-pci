package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Entité JPA de {@code eclosion.parametres} : une ligne par tenant ; règles de signal en JSON typé, sérialisé par le mappeur. */
@Entity
@Table(schema = "eclosion", name = "parametres")
public class ParametresEclosionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "catalogue_categories_id")
    private UUID catalogueCategoriesId;

    @Column(name = "catalogue_agents_id")
    private UUID catalogueAgentsId;

    @Column(name = "catalogue_mesures_id")
    private UUID catalogueMesuresId;

    @Column(name = "catalogue_programmes_id")
    private UUID catalogueProgrammesId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "regles_signal", nullable = false)
    private String reglesSignal;

    protected ParametresEclosionJpa() {
    }

    /** Catalogues désignés (nuls : non désignés) et règles de signal en JSON. */
    public record Colonnes(UUID categories, UUID agents, UUID mesures, UUID programmes, String reglesSignal) {
    }

    public ParametresEclosionJpa(UUID locataireId, Colonnes colonnes) {
        this.locataireId = locataireId;
        this.catalogueCategoriesId = colonnes.categories();
        this.catalogueAgentsId = colonnes.agents();
        this.catalogueMesuresId = colonnes.mesures();
        this.catalogueProgrammesId = colonnes.programmes();
        this.reglesSignal = colonnes.reglesSignal();
    }

    public Colonnes colonnes() {
        return new Colonnes(catalogueCategoriesId, catalogueAgentsId, catalogueMesuresId, catalogueProgrammesId, reglesSignal);
    }
}
