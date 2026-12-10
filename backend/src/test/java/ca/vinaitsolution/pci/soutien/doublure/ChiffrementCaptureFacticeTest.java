package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;

/** Le contrat du chiffrement exécuté contre la doublure. */
class ChiffrementCaptureFacticeTest implements ChiffrementCaptureContrat {

    private final ChiffrementCaptureFactice chiffrement = new ChiffrementCaptureFactice();

    @Override
    public ChiffrementCapture chiffrement() {
        return chiffrement;
    }
}
