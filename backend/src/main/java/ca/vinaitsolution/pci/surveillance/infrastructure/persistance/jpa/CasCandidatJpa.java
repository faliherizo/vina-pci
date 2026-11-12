package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code surveillance.cas} ; au plus un cas par définition et par résultat (contrainte d'unicité). */
@Entity
@Table(schema = "surveillance", name = "cas")
public class CasCandidatJpa {

    @Id
    private UUID id;

    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "installation_id", updatable = false)
    private UUID installationId;

    @Column(name = "definition_id", nullable = false, updatable = false)
    private UUID definitionId;

    @Column(name = "numero_version", nullable = false, updatable = false)
    private int numeroVersion;

    @Column(name = "resultat_id", nullable = false, updatable = false)
    private UUID resultatId;

    @Column(name = "detecte_le", nullable = false, updatable = false)
    private Instant detecteLe;

    protected CasCandidatJpa() {
    }

    public CasCandidatJpa(CasCandidat cas) {
        this.id = cas.id().valeur();
        this.locataireId = cas.locataire().valeur();
        this.patientId = cas.sujet().patient().valeur();
        this.installationId = cas.sujet().installation().map(InstallationRef::valeur).orElse(null);
        this.definitionId = cas.origine().definition().valeur();
        this.numeroVersion = cas.origine().numeroVersion();
        this.resultatId = cas.origine().resultat().valeur();
        this.detecteLe = cas.detecteLe();
    }

    public UUID id() {
        return id;
    }

    public UUID patientId() {
        return patientId;
    }

    public UUID installationId() {
        return installationId;
    }

    public UUID definitionId() {
        return definitionId;
    }

    public int numeroVersion() {
        return numeroVersion;
    }

    public UUID resultatId() {
        return resultatId;
    }

    public Instant detecteLe() {
        return detecteLe;
    }
}
