package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Statut de résultat (OBR-25) autre que préliminaire, final ou corrigé (table HL7 0123). */
public class StatutResultatNonPrisEnCharge extends RegleMetierViolee {

    public static final String CODE = "integration.resultat.statut-non-pris-en-charge";

    public StatutResultatNonPrisEnCharge() {
        super(CODE);
    }
}
