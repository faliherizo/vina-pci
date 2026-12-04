package ca.vinaitsolution.pci.patient.application.critere;

/**
 * Liste blanche des tris de la recherche de patients. Le nom, chiffré (ADR 0040), ne se trie pas en base : le tri par défaut est la
 * création, les plus récents d'abord.
 */
public enum ChampTriPatient {
    CREATION,
    DATE_NAISSANCE
}
