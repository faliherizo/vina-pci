package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;

/** Chiffrement au repos des captures (ADR 0060) : clé par tenant ; tenant et billet authentifiés. */
public interface ChiffrementCapture {

    CaptureChiffree chiffrer(LocataireId locataire, BilletId billet, Capture capture);

    Capture dechiffrer(LocataireId locataire, BilletId billet, CaptureChiffree capture);
}
