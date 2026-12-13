package ca.vinaitsolution.pci.transmission.domaine.valeur;

/**
 * En attente (jusqu'à l'acceptation), transmise, en exception sur refus explicite de la destination ; en mode manuel (ST-76,
 * réponses E-115 et E-117), à saisir à la main dans SI-SPIN, puis saisie manuellement.
 */
public enum StatutTransmission {
    EN_ATTENTE,
    TRANSMISE,
    EXCEPTION,
    A_SAISIR,
    SAISIE_MANUELLE
}
