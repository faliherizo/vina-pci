package ca.vinaitsolution.pci.organisation.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'opération exige une installation ouverte. */
public class InstallationFermee extends RegleMetierViolee {

    public static final String CODE = "organisation.installation.fermee";

    public InstallationFermee() {
        super(CODE);
    }
}
