package ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entité JPA de {@code organisation.installation} (ST-70 c, ADR 0039) : clé (tenant, identifiant) ; seule la fermeture se modifie,
 * la date de création est posée par la base.
 */
@Entity
@Table(schema = "organisation", name = "installation")
@IdClass(InstallationJpa.Cle.class)
public class InstallationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String code;

    @Column(nullable = false, updatable = false)
    private String nom;

    @Column(name = "active_du", nullable = false, updatable = false)
    private LocalDate activeDu;

    @Column(name = "active_au")
    private LocalDate activeAu;

    @Column(name = "type_installation_id", updatable = false)
    private UUID typeInstallationId;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Ce qui décrit l'installation à sa création. */
    public record Description(String code, String nom, UUID typeInstallationId) {
    }

    protected InstallationJpa() {
    }

    public InstallationJpa(Cle cle, Description description, LocalDate activeDu, LocalDate activeAu) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.code = description.code();
        this.nom = description.nom();
        this.typeInstallationId = description.typeInstallationId();
        this.activeDu = activeDu;
        this.activeAu = activeAu;
    }

    public void fermer(LocalDate fermeture) {
        this.activeAu = fermeture;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String nom() {
        return nom;
    }

    public LocalDate activeDu() {
        return activeDu;
    }

    public LocalDate activeAu() {
        return activeAu;
    }

    public UUID typeInstallationId() {
        return typeInstallationId;
    }
}
