package ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.UUID;

/** Paramètres des notifications du tenant (ST-32, R-5). */
@Entity
@Table(schema = "notification", name = "parametres")
public class ParametresNotificationJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    /** Verrouillage optimiste (ADR 0069) : version technique de la ligne, distincte de toute version métier. */
    @Version
    @Column(name = "version_ligne", nullable = false)
    private long versionLigne;

    @Column(name = "courriel_actif", nullable = false)
    private boolean courrielActif;

    protected ParametresNotificationJpa() {
    }

    public ParametresNotificationJpa(UUID locataireId, boolean courrielActif) {
        this.locataireId = locataireId;
        this.courrielActif = courrielActif;
    }

    public void definir(boolean actif) {
        courrielActif = actif;
    }

    public boolean courrielActif() {
        return courrielActif;
    }
}
