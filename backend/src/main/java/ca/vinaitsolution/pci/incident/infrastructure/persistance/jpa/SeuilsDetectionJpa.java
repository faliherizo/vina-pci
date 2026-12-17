package ca.vinaitsolution.pci.incident.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

/** Seuils propres au tenant, en lecture : l'écriture passe par l'insertion à clause de conflit de l'adaptateur (aucune course entre deux définitions). */
@Entity
@Table(schema = "incident", name = "seuils_detection")
public class SeuilsDetectionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(nullable = false)
    private int seuil;

    @Column(name = "fenetre_minutes", nullable = false)
    private int fenetreMinutes;

    protected SeuilsDetectionJpa() {
    }

    public int seuil() {
        return seuil;
    }

    public int fenetreMinutes() {
        return fenetreMinutes;
    }
}
