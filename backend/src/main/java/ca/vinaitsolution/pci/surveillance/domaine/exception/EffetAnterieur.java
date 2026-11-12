package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** La date d'effet doit suivre celle de la dernière version publiée (règle 7). */
public class EffetAnterieur extends RegleMetierViolee {

    public static final String CODE = "surveillance.definition.effet-anterieur";

    public EffetAnterieur() {
        super(CODE);
    }
}
