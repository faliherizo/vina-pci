package ca.vinaitsolution.pci.transmission.domaine.valeur;

/** Destinations externes (stratégies du code) ; le format de chacune relève de son canal (ST-07 b, Q-07). */
public enum DestinationTransmission {
    SI_SPIN,
    /** ST-28 (ADR 0038) : système d'admission de l'organisme, statut de porteur. */
    ADMISSION
}
