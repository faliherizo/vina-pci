package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/**
 * Port publié au module intégration (ST-38, ADR 0041) : applique une fusion reçue d'un système source. Les patients sont désignés par
 * leur UUID textuel, l'origine par un texte technique (jamais un identifiant du patient).
 */
public interface FusionsPatients {

    /** Vrai si la fusion a été appliquée, faux si les deux dossiers étaient déjà réunis. */
    boolean fusionner(LocataireId locataire, String survivant, String absorbe, String origine);
}
