package ca.vinaitsolution.pci.transmission.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/**
 * Seule une déclaration SI-SPIN à saisir ou en exception peut être marquée saisie manuellement (ST-76) : une déclaration transmise ou
 * déjà saisie ne l'est jamais deux fois, et un renvoi au système d'admission ne se saisit pas à la main.
 */
public class SaisieManuelleImpossible extends ConflitMetier {

    public static final String CODE = "transmission.saisie-impossible";

    public SaisieManuelleImpossible() {
        super(CODE);
    }
}
