package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;

/** Le contrat du rapport des événements exécuté contre la doublure en mémoire. */
class MesureEvenementsMemoireTest implements MesureEvenementsContrat {

    private final EvenementMemoire memoire = new EvenementMemoire();

    @Override
    public EvenementRepository evenements() {
        return memoire;
    }

    @Override
    public MesureEvenements mesure() {
        return new MesureEvenementsMemoire(memoire);
    }
}
