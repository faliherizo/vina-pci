package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Entité JPA de {@code eclosion.eclosion} et de ses collections (lieux, mesures, rattachements). Ouverture figée ; lieux et
 * mesures ajustables ; rattachements en ajout seul ; clôture renseignée une fois ; version comparée sous verrou.
 */
@Entity
@Table(schema = "eclosion", name = "eclosion")
public class EclosionJpa {

    @Id
    private UUID id;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(nullable = false, updatable = false)
    private String numero;

    @Column(name = "categorie_id", nullable = false, updatable = false)
    private UUID categorieId;

    @Column(name = "agent_id", updatable = false)
    private UUID agentId;

    @Column(nullable = false, updatable = false)
    private LocalDate debut;

    @Column(name = "ouverte_par", nullable = false, updatable = false)
    private String ouvertePar;

    @Column(name = "ouverte_le", nullable = false, updatable = false)
    private Instant ouverteLe;

    /** Système source d'une éclosion reprise (ST-50) ; nul pour une éclosion ouverte dans la plateforme. */
    @Column(name = "repris_de", updatable = false)
    private String reprisDe;

    private LocalDate fin;

    @Column(name = "cloturee_par")
    private String clotureePar;

    @Column(name = "cloturee_le")
    private Instant clotureeLe;

    @Column(nullable = false)
    private int version;

    @ElementCollection
    @CollectionTable(schema = "eclosion", name = "lieu", joinColumns = @JoinColumn(name = "eclosion_id"))
    @AttributeOverride(name = "valeur", column = @Column(name = "installation_id"))
    @Fetch(FetchMode.SUBSELECT)
    private Set<ReferenceJpa> lieux = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(schema = "eclosion", name = "mesure", joinColumns = @JoinColumn(name = "eclosion_id"))
    @AttributeOverride(name = "valeur", column = @Column(name = "mesure_id"))
    @Fetch(FetchMode.SUBSELECT)
    private Set<ReferenceJpa> mesures = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(schema = "eclosion", name = "rattachement", joinColumns = @JoinColumn(name = "eclosion_id"))
    @OrderBy("rattacheLe ASC, casId ASC")
    @Fetch(FetchMode.SUBSELECT)
    private Set<RattachementJpa> rattachements = new LinkedHashSet<>();

    protected EclosionJpa() {
    }

    public EclosionJpa(Eclosion eclosion) {
        Eclosion.Ouverture ouverture = eclosion.ouverture();
        this.id = eclosion.id().valeur();
        this.locataireId = eclosion.locataire().valeur();
        this.numero = ouverture.numero().valeur();
        this.categorieId = ouverture.categorie().valeur();
        this.agentId = ouverture.agent().map(ValeurRef::valeur).orElse(null);
        this.debut = ouverture.debut();
        this.ouvertePar = ouverture.signature().auteur().sujet();
        this.ouverteLe = ouverture.signature().le();
        this.reprisDe = ouverture.reprisDe().map(SystemeSource::valeur).orElse(null);
        appliquer(eclosion);
    }

    /** Recopie les parties modifiables : lieux et mesures (différence), nouveaux rattachements, clôture, version. */
    public final void appliquer(Eclosion eclosion) {
        remplacer(lieux, eclosion.perimetre().lieux().stream().map(InstallationRef::valeur).collect(Collectors.toSet()));
        remplacer(mesures, eclosion.perimetre().mesures().stream().map(ValeurRef::valeur).collect(Collectors.toSet()));
        eclosion.suivi().rattachements().stream().map(this::ligne).forEach(rattachements::add);
        eclosion.suivi().cloture().ifPresent(this::cloturer);
        this.version = eclosion.suivi().version();
    }

    private void remplacer(Set<ReferenceJpa> lignes, Set<UUID> valeurs) {
        Set<ReferenceJpa> voulues = valeurs.stream().map(valeur -> new ReferenceJpa(locataireId, valeur)).collect(Collectors.toSet());
        lignes.retainAll(voulues);
        lignes.addAll(voulues);
    }

    private RattachementJpa ligne(Rattachement rattachement) {
        return new RattachementJpa(locataireId, new RattachementJpa.Colonnes(rattachement.cas().valeur(),
                rattachement.justification(), rattachement.signature().auteur().sujet(), rattachement.signature().le()));
    }

    private void cloturer(Cloture cloture) {
        this.fin = cloture.fin();
        this.clotureePar = cloture.signature().auteur().sujet();
        this.clotureeLe = cloture.signature().le();
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String numero() {
        return numero;
    }

    public UUID categorieId() {
        return categorieId;
    }

    public UUID agentId() {
        return agentId;
    }

    public LocalDate debut() {
        return debut;
    }

    public String ouvertePar() {
        return ouvertePar;
    }

    public Instant ouverteLe() {
        return ouverteLe;
    }

    public String reprisDe() {
        return reprisDe;
    }

    public LocalDate fin() {
        return fin;
    }

    public String clotureePar() {
        return clotureePar;
    }

    public Instant clotureeLe() {
        return clotureeLe;
    }

    public int version() {
        return version;
    }

    public Set<UUID> lieux() {
        return lieux.stream().map(ReferenceJpa::valeur).collect(Collectors.toUnmodifiableSet());
    }

    public Set<UUID> mesures() {
        return mesures.stream().map(ReferenceJpa::valeur).collect(Collectors.toUnmodifiableSet());
    }

    public List<RattachementJpa.Colonnes> rattachements() {
        return rattachements.stream().map(RattachementJpa::colonnes).toList();
    }
}
