package ca.vinaitsolution.pci.integration.domaine.service;

import ca.vinaitsolution.pci.integration.domaine.valeur.DescriptionReprise;

/**
 * Gabarits de reprise publiés avec la solution (ST-47 à ST-50, CA-1) : l'en-tête de la description publiée de la nature et
 * deux lignes d'exemple **fictives** (une donnée en cours et une donnée levée ou clôturée ; pour les cas, deux programmes) ; jamais
 * une donnée réelle.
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

    public static String precautions() {
        return String.join(FIN_DE_LIGNE, DescriptionReprise.GABARIT_PRECAUTIONS.entete(),
                "FICTIF-0001,FICTIVE,CONTACT,SARM,2025-03-14 08:30,,",
                "FICTIF-0002,FICTIVE,GOUTTELETTES,INFLUENZA,2025-01-06 14:00,2025-01-13 09:00,FIN_CONTAGIOSITE") + FIN_DE_LIGNE;
    }

    public static String cas() {
        return String.join(FIN_DE_LIGNE, DescriptionReprise.GABARIT_CAS.entete(),
                "FICTIF-0001,FICTIVE,BACTERIEMIE_SARM,CONFIRME,2025-03-14",
                "FICTIF-0002,FICTIVE,DACD,EXCLU,2025-01-06") + FIN_DE_LIGNE;
    }

    /** Éclosions (ST-50) : une éclosion encore ouverte sur deux installations, une éclosion clôturée sans agent ni mesure. */
    public static String eclosions() {
        return String.join(FIN_DE_LIGNE, DescriptionReprise.GABARIT_ECLOSIONS.entete(),
                "FICTIF-ECL-01,FICTIVE|FICTIVE-2,COURTE_DUREE,NOROVIRUS,ISOLEMENT|COHORTE,2025-03-14,",
                "FICTIF-ECL-02,FICTIVE,LONGUE_DUREE,,,2025-01-06,2025-02-20") + FIN_DE_LIGNE;
    }
}
