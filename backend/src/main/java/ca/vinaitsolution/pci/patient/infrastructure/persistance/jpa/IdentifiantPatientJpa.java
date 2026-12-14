package ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Ligne de {@code patient.identifiant_patient} (ST-70 d, ADR 0006) : valeur chiffrée, empreinte pour la recherche exacte et
 * masque ; jamais de valeur en clair. Insérée une fois, jamais modifiée.
 */
@Entity
@Table(schema = "patient", name = "identifiant_patient")
@IdClass(PatientJpa.Cle.class)
public class IdentifiantPatientJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "type_identifiant_id", nullable = false, updatable = false)
    private UUID typeIdentifiantId;

    @Column(name = "installation_id", updatable = false)
    private UUID installationId;

    @Column(name = "valeur_chiffree", nullable = false, updatable = false)
    private byte[] valeurChiffree;

    @Column(nullable = false, updatable = false)
    private byte[] empreinte;

    @Column(nullable = false, updatable = false)
    private short longueur;

    @Column(name = "suffixe_visible", nullable = false, updatable = false)
    private String suffixeVisible;

    @Column(name = "est_unique", nullable = false, updatable = false)
    private boolean estUnique;

    /** Posée par la base à l'insertion. */
    @Column(name = "cree_le", insertable = false, updatable = false)
    private Instant creeLe;

    /** Rattachement : patient, type d'identifiant, installation facultative (portée installation). */
    public record Rattachement(UUID patientId, UUID typeIdentifiantId, UUID installationId) {
    }

    /** Valeur protégée : chiffrée, empreinte, masque, unicité dans le tenant. */
    public record Protection(byte[] valeurChiffree, byte[] empreinte, Masque masque, boolean estUnique) {
    }

    /** Longueur de la valeur et suffixe affichable. */
    public record Masque(int longueur, String suffixeVisible) {
    }

    protected IdentifiantPatientJpa() {
    }

    public IdentifiantPatientJpa(PatientJpa.Cle cle, Rattachement rattachement, Protection protection) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.patientId = rattachement.patientId();
        this.typeIdentifiantId = rattachement.typeIdentifiantId();
        this.installationId = rattachement.installationId();
        this.valeurChiffree = protection.valeurChiffree().clone();
        this.empreinte = protection.empreinte().clone();
        this.longueur = (short) protection.masque().longueur();
        this.suffixeVisible = protection.masque().suffixeVisible();
        this.estUnique = protection.estUnique();
    }

    public UUID id() {
        return id;
    }

    public UUID patientId() {
        return patientId;
    }

    public UUID typeIdentifiantId() {
        return typeIdentifiantId;
    }

    public UUID installationId() {
        return installationId;
    }

    public byte[] valeurChiffree() {
        return valeurChiffree.clone();
    }

    public Masque masque() {
        return new Masque(longueur, suffixeVisible);
    }

    public Instant creeLe() {
        return creeLe;
    }
}
