package ca.vinaitsolution.pci.transmission.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;

import java.time.Instant;
import java.util.List;

/** Boîte d'envoi des transmissions du tenant. */
public interface TransmissionRepository {

    void ajouter(Transmission transmission);

    /** Transmissions en attente dont le prochain essai est échu, les plus anciennes d'abord, au plus {@code limite}. */
    List<Transmission> aDistribuer(LocataireId locataire, Instant maintenant, int limite);

    void mettreAJour(Transmission transmission);
}
