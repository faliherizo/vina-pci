package ca.vinaitsolution.pci.soutien.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.PartitionKey;

import java.util.UUID;

/** Entité JPA de {@code soutien.capture_billet} : capture chiffrée (ADR 0060), écrite une fois avec le billet. */
@Entity
@Table(schema = "soutien", name = "capture_billet")
public class CaptureBilletJpa {

    @Id
    @Column(name = "billet_id")
    private UUID billetId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @PartitionKey
    @Column(name = "locataire_id", nullable = false, updatable = false)
    private UUID locataireId;

    @Column(name = "type_capture", nullable = false, updatable = false)
    private String typeCapture;

    @Column(nullable = false, updatable = false)
    private byte[] contenu;

    protected CaptureBilletJpa() {
    }

    public CaptureBilletJpa(LocataireId locataire, BilletId billet, CaptureChiffree capture) {
        this.billetId = billet.valeur();
        this.locataireId = locataire.valeur();
        this.typeCapture = capture.type().name();
        this.contenu = capture.contenu();
    }

    public UUID locataireId() {
        return locataireId;
    }

    public String typeCapture() {
        return typeCapture;
    }

    public byte[] contenu() {
        return contenu.clone();
    }

    @Override
    public String toString() {
        return "CaptureBilletJpa[" + billetId + "]";
    }
}
