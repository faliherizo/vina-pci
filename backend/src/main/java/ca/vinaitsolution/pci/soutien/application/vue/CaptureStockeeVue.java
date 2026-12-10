package ca.vinaitsolution.pci.soutien.application.vue;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;

/** Capture telle que stockée, avec son tenant : il faut le connaître pour la déchiffrer (clé par tenant). */
public record CaptureStockeeVue(LocataireId locataire, CaptureChiffree capture) {
}
