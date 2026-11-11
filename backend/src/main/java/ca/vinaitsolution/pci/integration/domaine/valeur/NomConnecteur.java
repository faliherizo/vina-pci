package ca.vinaitsolution.pci.integration.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

public record NomConnecteur(String valeur) {

    static final String INVALIDE = "integration.connecteur.nom-invalide";

    public NomConnecteur {
        if (valeur == null || valeur.strip().length() < 2 || valeur.length() > 100) {
            throw ValidationEchouee.surLeChamp("nom", INVALIDE);
        }
        valeur = valeur.strip();
    }
}
