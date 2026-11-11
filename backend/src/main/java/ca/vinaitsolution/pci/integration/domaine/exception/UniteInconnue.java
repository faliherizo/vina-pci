package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'unité transmise n'est pas une unité de l'installation du connecteur (jamais de valeur par défaut). */
public class UniteInconnue extends RegleMetierViolee {

    public static final String CODE = "integration.unite-inconnue";

    public UniteInconnue() {
        super(CODE);
    }
}
