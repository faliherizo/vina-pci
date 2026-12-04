package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;

import java.util.UUID;

/** Contrat des avis d'arrêt contre la doublure. */
class AvisArretMemoireTest implements AvisArretContrat {

    private final AvisArretMemoire avis = new AvisArretMemoire();

    @Override
    public AvisArretRepository avis() {
        return avis;
    }

    @Override
    public AvisArretLecture console() {
        return avis;
    }

    @Override
    public ArretsEnVigueurLecture bandeau() {
        return avis;
    }

    @Override
    public LocataireId tenantInscrit() {
        return new LocataireId(UUID.randomUUID());
    }
}
