package ca.vinaitsolution.pci.surveillance.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'auteur d'un brouillon ne peut pas l'approuver lui-même (ST-03, CA-1). */
public class AutoApprobation extends RegleMetierViolee {

    public static final String CODE = "surveillance.definition.auto-approbation";

    public AutoApprobation() {
        super(CODE);
    }
}
