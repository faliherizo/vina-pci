package ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Entité JPA de {@code alerte.portage} : déclaration figée, levée renseignée une seule fois (règle 6). */
@Entity
@Table(schema = "alerte", name = "portage")
public class PortageJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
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

    @Column(name = "origine_notes")
    private String origineNotes;

    @Column(name = "origine_prelevement_le")
    private LocalDate originePrelevementLe;

    @Column(name = "origine_resultat")
    private String origineResultat;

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

    /** Conserve l'origine d'un portage repris (ST-54). */
    public void annoter(OriginePortage origine) {
        this.origineNotes = origine.notes().orElse(null);
        this.originePrelevementLe = origine.prelevementLe().orElse(null);
        this.origineResultat = origine.resultat().orElse(null);
    }

    public OriginePortage origine() {
        return new OriginePortage(Optional.ofNullable(origineNotes), Optional.ofNullable(originePrelevementLe),
                Optional.ofNullable(origineResultat));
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
