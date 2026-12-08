package ca.vinaitsolution.pci.identiteoidc.doublure;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefi;

import java.util.Optional;

/** Doublure en mémoire du registre ; même contrat que l'adaptateur des notes de session (RegistreDefiContrat). */
public final class RegistreDefiMemoire implements RegistreDefi {

    private DefiAntiRobot enAttente;

    @Override
    public void conserver(DefiAntiRobot defi) {
        enAttente = defi;
    }

    @Override
    public Optional<DefiAntiRobot> retirer() {
        Optional<DefiAntiRobot> defi = Optional.ofNullable(enAttente);
        enAttente = null;
        return defi;
    }
}
