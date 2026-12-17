package ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.ContenuBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Signalement;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Suivi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.time.Instant;
import java.util.UUID;

/** Entité JPA de {@code soutien.billet} : signalement figé à la création, suivi recopié à chaque changement. */
@Entity
@Table(schema = "soutien", name = "billet")
public class BilletJpa {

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
    private String demandeur;

    @Column(nullable = false, updatable = false)
    private String titre;

    @Column(nullable = false, updatable = false)
    private String description;

    @Column(nullable = false, updatable = false)
    private String ecran;

    @Column(name = "a_capture", nullable = false, updatable = false)
    private boolean aCapture;

    @Column(name = "cree_le", nullable = false, updatable = false)
    private Instant creeLe;

    @Column(nullable = false)
    private String priorite;

    @Column(nullable = false)
    private String statut;

    @Column(name = "echeance_prise_en_charge", nullable = false)
    private Instant echeancePriseEnCharge;

    @Column(name = "echeance_resolution", nullable = false)
    private Instant echeanceResolution;

    @Column(name = "pris_en_charge_le")
    private Instant prisEnChargeLe;

    @Column(name = "resolu_le")
    private Instant resoluLe;

    protected BilletJpa() {
    }

    public BilletJpa(Billet billet) {
        Signalement signalement = billet.signalement();
        ContenuBillet contenu = signalement.contenu();
        this.id = billet.id().valeur();
        this.locataireId = signalement.locataire().valeur();
        this.demandeur = signalement.demandeur().sujet();
        this.titre = contenu.titre().valeur();
        this.description = contenu.description().valeur();
        this.ecran = contenu.ecran().valeur();
        this.aCapture = contenu.aCapture();
        this.creeLe = signalement.creeLe();
        appliquer(billet);
    }

    /** Recopie le suivi, seule partie modifiable du billet. */
    public final void appliquer(Billet billet) {
        Suivi suivi = billet.suivi();
        this.priorite = suivi.priorite().name();
        this.statut = suivi.statut().name();
        this.echeancePriseEnCharge = suivi.echeances().priseEnCharge();
        this.echeanceResolution = suivi.echeances().resolution();
        this.prisEnChargeLe = suivi.jalons().prisEnChargeLe().orElse(null);
        this.resoluLe = suivi.jalons().resoluLe().orElse(null);
    }

    public UUID id() {
        return id;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String demandeur() {
        return demandeur;
    }

    public String titre() {
        return titre;
    }

    public String description() {
        return description;
    }

    public String ecran() {
        return ecran;
    }

    public boolean aCapture() {
        return aCapture;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public String priorite() {
        return priorite;
    }

    public String statut() {
        return statut;
    }

    public Instant echeancePriseEnCharge() {
        return echeancePriseEnCharge;
    }

    public Instant echeanceResolution() {
        return echeanceResolution;
    }

    public Instant prisEnChargeLe() {
        return prisEnChargeLe;
    }

    public Instant resoluLe() {
        return resoluLe;
    }

    /** Le texte d'un billet n'apparaît jamais dans un journal (ADR 0060). */
    @Override
    public String toString() {
        return "BilletJpa[" + id + "]";
    }
}
