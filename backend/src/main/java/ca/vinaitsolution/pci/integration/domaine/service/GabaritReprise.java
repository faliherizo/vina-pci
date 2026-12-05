package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;

/**
 * Gabarit de reprise publié avec la solution (ST-47, CA-1) : l'en-tête de la description {@link DescriptionReprise#GABARIT_PORTAGES}
 * et deux lignes d'exemple **fictives** (un portage actif, un portage levé) ; jamais une donnée réelle.
 */
public final class GabaritReprise {

    private static final String FIN_DE_LIGNE = "\r\n";

    private GabaritReprise() {
    }

    public static String portages() {
        return String.join(FIN_DE_LIGNE, DescriptionReprise.GABARIT_PORTAGES.entete(),
                "FICTIF-0001,SARM,2025-03-14,,",
                "FICTIF-0002,ERV,2025-01-06,2025-06-30,NEGATIVATION") + FIN_DE_LIGNE;
    }
}
