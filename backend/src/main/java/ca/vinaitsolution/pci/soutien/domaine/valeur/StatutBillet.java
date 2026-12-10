package ca.vinaitsolution.pci.soutien.domaine.valeur;

/** Cycle de vie d'un billet (ST-68). Un billet résolu ou fermé n'est plus « ouvert ». */
public enum StatutBillet {
    NOUVEAU,
    PRIS_EN_CHARGE,
    EN_ATTENTE_DEMANDEUR,
    RESOLU,
    FERME;

    public boolean estOuvert() {
        return this != RESOLU && this != FERME;
    }
}
