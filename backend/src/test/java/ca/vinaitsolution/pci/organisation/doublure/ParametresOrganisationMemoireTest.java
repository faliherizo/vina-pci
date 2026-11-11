package ca.vinaitsolution.pci.organisation.doublure;

import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;

class ParametresOrganisationMemoireTest implements ParametresOrganisationContrat {

    private final ParametresOrganisationMemoire memoire = new ParametresOrganisationMemoire();

    @Override
    public ParametresOrganisationRepository parametres() {
        return memoire;
    }
}
