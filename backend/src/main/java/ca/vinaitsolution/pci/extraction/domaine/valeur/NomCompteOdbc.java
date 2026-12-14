package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.regex.Pattern;

/**
 * Nom de connexion d'un compte ODBC (ST-74, ADR 0064) : « odbc_ » suivi de 16 chiffres hexadécimaux tirés au hasard. Le motif fixe
 * empêche de désigner un autre rôle de la base ; la base le vérifie de nouveau.
 */
public record NomCompteOdbc(String valeur) {

    public static final String INVALIDE = "extraction.compte-odbc-invalide";
    private static final Pattern FORME = Pattern.compile("odbc_[0-9a-f]{16}");

    public NomCompteOdbc {
        if (valeur == null || !FORME.matcher(valeur).matches()) {
            throw ValidationEchouee.surLeChamp("nom", INVALIDE);
        }
    }
}
