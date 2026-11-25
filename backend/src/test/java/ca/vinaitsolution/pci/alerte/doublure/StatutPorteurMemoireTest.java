package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur.StatutPorteurAdaptateur;

/** Le contrat du statut de porteur exécuté sur les portages de la doublure en mémoire. */
class StatutPorteurMemoireTest implements StatutPorteurContrat {

    private final AlerteMemoire memoire = new AlerteMemoire();

    @Override
    public PortageRepository portages() {
        return memoire;
    }

    @Override
    public StatutPorteur statut() {
        return new StatutPorteurAdaptateur(memoire);
    }
}
