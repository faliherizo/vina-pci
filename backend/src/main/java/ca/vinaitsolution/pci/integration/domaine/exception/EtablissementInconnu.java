package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** L'établissement reçu (PV1-3.4) n'est le code d'aucune installation du tenant (ST-30) : jamais de rattachement par défaut. */
public class EtablissementInconnu extends RegleMetierViolee {

    public static final String CODE = "integration.installation-inconnue";

    public EtablissementInconnu() {
        super(CODE);
    }
}
