package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;

class ChiffrementNomsFacticeTest implements ChiffrementNomsContrat {

    private final ChiffrementNomsFactice chiffrement = new ChiffrementNomsFactice();

    @Override
    public ChiffrementNoms chiffrementNoms() {
        return chiffrement;
    }
}
