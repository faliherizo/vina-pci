package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/**
 * Aucun patient du tenant ne porte les identifiants transmis, et le message ne permet pas d'en inscrire un (ST-51 : un rendez-vous
 * ne crée jamais de dossier ; l'ADT ou la reprise le crée d'abord).
 */
public class PatientNonRapproche extends RegleMetierViolee {

    public static final String CODE = "integration.patient-inconnu";

    public PatientNonRapproche() {
        super(CODE);
    }
}
