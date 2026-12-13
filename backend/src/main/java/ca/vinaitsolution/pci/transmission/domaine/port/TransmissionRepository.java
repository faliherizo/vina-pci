package ca.vinaitsolution.pci.transmission.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Boîte d'envoi des transmissions du tenant. */
public interface TransmissionRepository {

    void ajouter(Transmission transmission);

    /** Transmissions en attente dont le prochain essai est échu, les plus anciennes d'abord, au plus {@code limite}. */
    List<Transmission> aDistribuer(LocataireId locataire, Instant maintenant, int limite);

    /** Déclarations encore à saisir à la main (ST-76), les plus anciennes d'abord, au plus {@code limite}. */
    List<Transmission> aSaisir(LocataireId locataire, int limite);

    /** Transmission du tenant ; vide si elle n'existe pas ou appartient à un autre tenant. */
    Optional<Transmission> charger(LocataireId locataire, TransmissionId id);

    void mettreAJour(Transmission transmission);

    /**
     * Remplace le suivi seulement si la transmission est encore dans le statut lu (ST-76) : deux saisies simultanées, ou une saisie et une
     * reprise par la distribution, ne s'écrasent jamais. Faux si le statut a changé entre-temps.
     */
    boolean mettreAJourSiEncore(Transmission transmission, StatutTransmission lu);
}
