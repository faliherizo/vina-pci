package ca.vinaitsolution.pci.audit.domaine.valeur;

/** Natures de consultation sensible consignées (MCD §5) ; invariant de la preuve, pas une liste métier configurable. */
public enum NatureConsultation {
    DEMASQUAGE_IDENTIFIANT,
    /** Patient présent dans un export nominatif (ST-08, CA-3) ; l'élément est l'export. */
    EXPORT_NOMINATIF
}
