package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.port.AlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.OriginePortage;

import java.util.Optional;

/** Le contrat des dépôts exécuté contre la doublure en mémoire. */
class AlerteMemoireTest implements AlerteRepositoryContrat {

    private final AlerteMemoire memoire = new AlerteMemoire();

    @Override
    public PortageRepository portages() {
        return memoire;
    }

    @Override
    public AlerteRepository alertes() {
        return memoire;
    }

    @Override
    public ParametresAlerteRepository parametres() {
        return memoire;
    }

    @Override
    public Optional<OriginePortage> origineRelue(Portage portage) {
        return memoire.origine(portage.id());
    }
}
