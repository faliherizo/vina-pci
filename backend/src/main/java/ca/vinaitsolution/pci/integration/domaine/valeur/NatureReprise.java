package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Nature des données reprises du système maison (ADR 0050) : les portages d'abord (ST-47), puis les précautions additionnelles
 * (ST-48), les cas de surveillance (ST-49) et les éclosions (ST-50).
 */
public enum NatureReprise {
    PORTAGE,
    PRECAUTION,
    CAS,
    ECLOSION
}
