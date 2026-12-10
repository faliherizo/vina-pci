package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.EtatsLocatairesLecture;
import ca.vinaitsolution.pci.locataire.application.port.LocataireLecture;

import java.util.Set;

/** Contrat du registre des tenants contre la doublure en mémoire (LSP). */
class RegistreLocatairesMemoireTest implements RegistreLocatairesContrat {

    private final RegistreLocatairesMemoire registre = new RegistreLocatairesMemoire();

    @Override
    public LocataireLecture lecture() {
        return registre;
    }

    @Override
    public EtatsLocatairesLecture etats() {
        return registre;
    }

    @Override
    public LocataireId inscrire(String code, String nom, boolean estActif, Set<String> inactifs) {
        return registre.inscrire(code, nom, estActif, inactifs);
    }
}
