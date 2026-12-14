package ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Consultation sensible (MT-09 c), portable (ST-70 c) : écrite une fois, jamais modifiée ni supprimée, le rôle applicatif n'ayant ni
 * {@code UPDATE} ni {@code DELETE} sur la table (preuve inaltérable).
 */
@Entity
@Table(schema = "audit", name = "consultation_sensible")
@IdClass(ConsultationSensibleJpa.Cle.class)
public class ConsultationSensibleJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String acteur;

    @Column(nullable = false, updatable = false)
    private String nature;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "element_id", nullable = false, updatable = false)
    private UUID elementId;

    @Column(updatable = false)
    private String motif;

    @Column(nullable = false, updatable = false)
    private Instant horodatage;

    /** Clé (tenant, identifiant). */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Qui a consulté quoi, quand et pourquoi. */
    public record Detail(String acteur, String nature, UUID patientId, UUID elementId, String motif, Instant horodatage) {
    }

    protected ConsultationSensibleJpa() {
    }

    public ConsultationSensibleJpa(Cle cle, Detail detail) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.acteur = detail.acteur();
        this.nature = detail.nature();
        this.patientId = detail.patientId();
        this.elementId = detail.elementId();
        this.motif = detail.motif();
        this.horodatage = detail.horodatage();
    }

    public UUID id() {
        return id;
    }

    public Detail detail() {
        return new Detail(acteur, nature, patientId, elementId, motif, horodatage);
    }
}
