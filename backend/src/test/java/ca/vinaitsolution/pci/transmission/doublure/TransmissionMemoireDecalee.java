package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Boîte d'envoi où une autre personne saisit la déclaration juste après chaque lecture (ST-76) : simule deux saisies simultanées de la
 * même déclaration.
 */
public final class TransmissionMemoireDecalee implements TransmissionRepository {

    private final TransmissionMemoire memoire;

    public TransmissionMemoireDecalee(TransmissionMemoire memoire) {
        this.memoire = memoire;
    }

    @Override
    public void ajouter(Transmission transmission) {
        memoire.ajouter(transmission);
    }

    @Override
    public List<Transmission> aDistribuer(LocataireId locataire, Instant maintenant, int limite) {
        return memoire.aDistribuer(locataire, maintenant, limite);
    }

    @Override
    public List<Transmission> aSaisir(LocataireId locataire, int limite) {
        return memoire.aSaisir(locataire, limite);
    }

    @Override
    public Optional<Transmission> charger(LocataireId locataire, TransmissionId id) {
        Optional<Transmission> lue = memoire.charger(locataire, id);
        memoire.charger(locataire, id).ifPresent(autre -> {
            autre.saisieManuellement(new Acteur("autre-conseillere"), TransmissionFabrique.MAINTENANT);
            memoire.mettreAJour(autre);
        });
        return lue;
    }

    @Override
    public void mettreAJour(Transmission transmission) {
        memoire.mettreAJour(transmission);
    }

    @Override
    public boolean mettreAJourSiEncore(Transmission transmission, StatutTransmission lu) {
        return memoire.mettreAJourSiEncore(transmission, lu);
    }
}
