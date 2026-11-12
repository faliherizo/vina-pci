package ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Entité JPA de {@code alerte.portage} : déclaration figée, levée renseignée une seule fois (règle 6). */
@Entity
@Table(schema = "alerte", name = "portage")
public class PortageJpa {

    @Id
    private UUID id;

    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "agent_id", nullable = false, updatable = false)
    private UUID agentId;

    @Column(nullable = false, updatable = false)
    private LocalDate debut;

    @Column(name = "cas_id", updatable = false)
    private UUID casId;

    @Column(name = "declare_par", nullable = false, updatable = false)
    private String declarePar;

    @Column(name = "declare_le", nullable = false, updatable = false)
    private Instant declareLe;

    private LocalDate fin;

    @Column(name = "motif_fin_id")
    private UUID motifFinId;

    @Column(name = "leve_par")
    private String levePar;

    @Column(name = "leve_le")
    private Instant leveLe;

    protected PortageJpa() {
    }

    public PortageJpa(Portage portage) {
        Portage.Declaration declaration = portage.declaration();
        this.id = portage.id().valeur();
        this.locataireId = portage.locataire().valeur();
        this.patientId = declaration.patient().valeur();
        this.agentId = declaration.agent().valeur();
        this.debut = declaration.debut();
        this.casId = declaration.cas().map(CasRef::valeur).orElse(null);
        this.declarePar = declaration.signature().auteur().sujet();
        this.declareLe = declaration.signature().le();
        appliquer(portage);
    }

    /** Recopie la levée, seule partie modifiable. */
    public final void appliquer(Portage portage) {
        portage.levee().ifPresent(levee -> {
            this.fin = levee.fin();
            this.motifFinId = levee.motif().valeur();
            this.levePar = levee.signature().auteur().sujet();
            this.leveLe = levee.signature().le();
        });
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID patientId() {
        return patientId;
    }

    public UUID agentId() {
        return agentId;
    }

    public LocalDate debut() {
        return debut;
    }

    public UUID casId() {
        return casId;
    }

    public String declarePar() {
        return declarePar;
    }

    public Instant declareLe() {
        return declareLe;
    }

    public LocalDate fin() {
        return fin;
    }

    public UUID motifFinId() {
        return motifFinId;
    }

    public String levePar() {
        return levePar;
    }

    public Instant leveLe() {
        return leveLe;
    }
}
