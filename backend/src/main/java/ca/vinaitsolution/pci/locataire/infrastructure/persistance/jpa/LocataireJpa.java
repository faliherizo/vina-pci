package ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Ligne du registre des tenants (ADR 0011), portable (ADR 0039, ST-70 c) : les modules désactivés en tableau (PostgreSQL) ou en XML
 * (SQL Server), la demande de destruction et le fournisseur d'identité en document JSON. La date de création et les critères de
 * recherche du fournisseur sont posés par la base.
 */
@Entity
@Table(schema = "locataire", name = "locataire")
public class LocataireJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(nullable = false, updatable = false)
    private String code;

    @Column(nullable = false, updatable = false)
    private String nom;

    @Column(name = "langues_actives", nullable = false, updatable = false)
    private String languesActives;

    @Column(name = "fuseau_horaire", nullable = false, updatable = false)
    private String fuseauHoraire;

    @Column(name = "administrateur_initial", nullable = false, updatable = false)
    private String administrateurInitial;

    @Column(name = "motif_suspension")
    private String motifSuspension;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "destruction")
    private String destruction;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "modules_inactifs", nullable = false)
    private String[] modulesInactifs = new String[0];

    @Column(name = "offre_id")
    private UUID offreId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "fournisseur_identite")
    private String fournisseurIdentite;

    /** Critères dérivés du document par la base (colonnes générées), jamais écrits par l'application. */
    @Column(insertable = false, updatable = false)
    private String emetteur;

    @Column(name = "fournisseur_actif", insertable = false, updatable = false)
    private boolean fournisseurActif;

    @Column(name = "visible_au_choix", insertable = false, updatable = false)
    private boolean visibleAuChoix;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    protected LocataireJpa() {
    }

    public LocataireJpa(UUID locataireId, Profil profil, String motifSuspension, Instant inscritLe) {
        this.locataireId = locataireId;
        this.code = profil.code();
        this.nom = profil.nom();
        this.languesActives = profil.langues();
        this.fuseauHoraire = profil.fuseau();
        this.administrateurInitial = profil.administrateur();
        this.motifSuspension = motifSuspension;
        this.modifieLe = inscritLe;
    }

    public void suspendre(String motif, Instant le) {
        this.motifSuspension = motif;
        this.modifieLe = le;
    }

    public void consignerDestruction(String document, Instant le) {
        this.destruction = document;
        this.modifieLe = le;
    }

    public void regler(String[] inactifs, UUID offre, Instant le) {
        this.modulesInactifs = inactifs.clone();
        this.offreId = offre;
        this.modifieLe = le;
    }

    public void designerFournisseur(String document, Instant le) {
        this.fournisseurIdentite = document;
        this.modifieLe = le;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public Profil profil() {
        return new Profil(code, nom, languesActives, fuseauHoraire, administrateurInitial);
    }

    public String code() {
        return code;
    }

    public String nom() {
        return nom;
    }

    public String motifSuspension() {
        return motifSuspension;
    }

    public String destruction() {
        return destruction;
    }

    public String[] modulesInactifs() {
        return modulesInactifs == null ? new String[0] : modulesInactifs.clone();
    }

    public UUID offreId() {
        return offreId;
    }

    public String fournisseurIdentite() {
        return fournisseurIdentite;
    }

    /** Colonnes du profil, fixées à l'inscription ; langues séparées par des virgules. */
    public record Profil(String code, String nom, String langues, String fuseau, String administrateur) {
    }
}
