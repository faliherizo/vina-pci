package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.port.FournisseurIdentiteRepository;

class FournisseurIdentiteMemoireTest implements FournisseurIdentiteContrat {

    private final FournisseurIdentiteMemoire memoire = new FournisseurIdentiteMemoire();

    @Override
    public FournisseurIdentiteRepository fournisseurs() {
        return memoire;
    }

    @Override
    public LocataireId tenant() {
        return memoire.inscrire();
    }
}
