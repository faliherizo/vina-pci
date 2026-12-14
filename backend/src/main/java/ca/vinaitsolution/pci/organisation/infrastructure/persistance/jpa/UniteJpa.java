package ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Entité JPA de {@code organisation.unite} (ST-70 c, ADR 0039) : la clé étrangère composite (tenant, installation) interdit de
 * rattacher une unité à l'installation d'un autre tenant ; seule la clientèle se modifie (ST-36 b).
 */
@Entity
@Table(schema = "organisation", name = "unite")
@IdClass(InstallationJpa.Cle.class)
public class UniteJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(nullable = false, updatable = false)
    private String code;

    @Column(nullable = false, updatable = false)
    private String nom;

    @Column(name = "clientele_id")
    private UUID clienteleId;

    protected UniteJpa() {
    }

    public UniteJpa(InstallationJpa.Cle cle, UUID installationId, InstallationJpa.Description description) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.installationId = installationId;
        this.code = description.code();
        this.nom = description.nom();
    }

    public void attribuerClientele(UUID clientele) {
        this.clienteleId = clientele;
    }

    public UUID id() {
        return id;
    }

    public UUID installationId() {
        return installationId;
    }

    public String code() {
        return code;
    }

    public String nom() {
        return nom;
    }

    public UUID clienteleId() {
        return clienteleId;
    }
}
