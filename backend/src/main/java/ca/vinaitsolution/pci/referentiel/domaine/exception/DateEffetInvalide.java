package ca.vinaitsolution.pci.referentiel.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** La date de fin précède le début d'effet. */
public class DateEffetInvalide extends RegleMetierViolee {

    public static final String CODE = "referentiel.date-effet-invalide";

    public DateEffetInvalide() {
        super(CODE);
    }
}
