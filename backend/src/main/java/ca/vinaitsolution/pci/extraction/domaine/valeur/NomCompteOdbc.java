package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.regex.Pattern;

/**
 * Nom de connexion d'un compte ODBC (ST-74, ADR 0064) : en mode MOT_DE_PASSE, « odbc_ » suivi de 16 chiffres hexadécimaux tirés au
 * hasard ; en mode ENTRA, l'identité Entra rattachée ({@link IdentiteEntra}, ST-77). Les deux motifs fermés empêchent de désigner un
 * autre principal de la base ; la base les vérifie de nouveau.
 */
public record NomCompteOdbc(String valeur) {

    public static final String INVALIDE = "extraction.compte-odbc-invalide";
    private static final Pattern FORME = Pattern.compile("odbc_[0-9a-f]{16}|[A-Za-z0-9._-]+@[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)+");
    private static final int LONGUEUR_MAXIMALE = IdentiteEntra.LONGUEUR_MAXIMALE;

    public NomCompteOdbc {
        if (valeur == null || valeur.length() > LONGUEUR_MAXIMALE || !FORME.matcher(valeur).matches()) {
            throw ValidationEchouee.surLeChamp("nom", INVALIDE);
        }
    }
}
