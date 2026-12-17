package ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.PartitionKey;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Entité JPA de {@code analytique.exercice_financier} (ST-16 b) : nom figé, périodes en JSON typé par le mappeur. */
@Entity
@Table(schema = "analytique", name = "exercice_financier")
public class ExerciceFinancierJpa {

    @Id
    private UUID id;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(nullable = false, updatable = false)
    private String nom;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String periodes;

    protected ExerciceFinancierJpa() {
    }

    public ExerciceFinancierJpa(UUID id, UUID locataireId, String nom, String periodes) {
        this.id = id;
        this.locataireId = locataireId;
        this.nom = nom;
        this.periodes = periodes;
    }

    public void redefinir(String nouvelles) {
        this.periodes = nouvelles;
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String nom() {
        return nom;
    }

    public String periodes() {
        return periodes;
    }
}
