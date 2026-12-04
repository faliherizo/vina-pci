package ca.vinaitsolution.pci.locataire.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.ArrayList;
import java.util.List;

/** Message du bandeau dans les deux langues du produit (ST-41, règle 3) : chacun de 1 à 500 caractères utiles. */
public record MessageAvis(String francais, String anglais) {

    static final String INVALIDE = "locataire.arret.message-invalide";
    static final int LONGUEUR_MAXIMALE = 500;

    public MessageAvis {
        List<ErreurChamp> erreurs = new ArrayList<>();
        if (estInvalide(francais)) {
            erreurs.add(new ErreurChamp("messageFr", INVALIDE));
        }
        if (estInvalide(anglais)) {
            erreurs.add(new ErreurChamp("messageEn", INVALIDE));
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        francais = francais.strip();
        anglais = anglais.strip();
    }

    private static boolean estInvalide(String texte) {
        return texte == null || texte.isBlank() || texte.strip().length() > LONGUEUR_MAXIMALE;
    }
}
