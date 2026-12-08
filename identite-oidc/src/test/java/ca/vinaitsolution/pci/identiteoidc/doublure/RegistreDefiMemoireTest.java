package ca.vinaitsolution.pci.identiteoidc.doublure;

import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefiContrat;

class RegistreDefiMemoireTest extends RegistreDefiContrat {

    @Override
    protected RegistreDefi registre() {
        return new RegistreDefiMemoire();
    }
}
