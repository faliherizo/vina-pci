package ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Avis d'arrêt planifié (ST-41), donnée de l'éditeur. Les tenants visés sont dans {@code plateforme.avis_arret_cible} : la RLS n'en
 * montre à un tenant que la ligne qui le désigne.
 */
@Entity
@Table(schema = "plateforme", name = "avis_arret")
public class AvisArretJpa {

    @Id
    @Column(name = "avis_arret_id")
    private UUID avisArretId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(nullable = false, updatable = false)
    private Instant debut;

    @Column(nullable = false, updatable = false)
    private Instant fin;

    @Column(name = "message_fr", nullable = false, updatable = false)
    private String messageFr;

    @Column(name = "message_en", nullable = false, updatable = false)
    private String messageEn;

    @Column(name = "tous_locataires", nullable = false, updatable = false)
    private boolean tousLocataires;

    @ElementCollection
    @CollectionTable(schema = "plateforme", name = "avis_arret_cible", joinColumns = @JoinColumn(name = "avis_arret_id"))
    @Column(name = "locataire_vise", nullable = false)
    private Set<UUID> locataires = new HashSet<>();

    @Column(name = "publie_le", nullable = false, updatable = false)
    private Instant publieLe;

    @Column(name = "retire_le")
    private Instant retireLe;

    protected AvisArretJpa() {
    }

    public AvisArretJpa(UUID avisArretId, Contenu contenu, Instant publieLe, Instant retireLe) {
        this.avisArretId = avisArretId;
        this.debut = contenu.debut();
        this.fin = contenu.fin();
        this.messageFr = contenu.messageFr();
        this.messageEn = contenu.messageEn();
        this.tousLocataires = contenu.tousLocataires();
        this.locataires = new HashSet<>(contenu.locataires());
        this.publieLe = publieLe;
        this.retireLe = retireLe;
    }

    /** Seule colonne modifiable : le contenu d'un avis publié ne change pas. */
    public void retirer(Instant le) {
        this.retireLe = le;
    }

    public UUID avisArretId() {
        return avisArretId;
    }

    public Contenu contenu() {
        return new Contenu(debut, fin, messageFr, messageEn, tousLocataires, Set.copyOf(locataires));
    }

    public Instant publieLe() {
        return publieLe;
    }

    public Instant retireLe() {
        return retireLe;
    }

    /** Colonnes fixées à la publication. */
    public record Contenu(Instant debut, Instant fin, String messageFr, String messageEn, boolean tousLocataires, Set<UUID> locataires) {
    }
}
