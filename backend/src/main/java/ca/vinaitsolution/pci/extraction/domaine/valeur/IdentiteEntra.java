package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.regex.Pattern;

/**
 * Nom d'utilisateur principal Entra ID d'un analyste de l'organisme (« analyste@organisme.ca », ST-77, ADR 0064) : une seule arobase,
 * un domaine à point, lettres et chiffres ASCII, point, tiret et soulignement seulement, 128 caractères au plus. Le motif interdit
 * crochets, guillemets et espaces : le nom est ensuite cité par la base, qui le vérifie de nouveau.
 */
public record IdentiteEntra(String valeur) {

    public static final String INVALIDE = "extraction.identite-entra-invalide";
    public static final int LONGUEUR_MAXIMALE = 128;
    private static final Pattern FORME = Pattern.compile("[A-Za-z0-9._-]+@[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)+");

    public IdentiteEntra {
        if (valeur == null || valeur.strip().length() > LONGUEUR_MAXIMALE || !FORME.matcher(valeur.strip()).matches()) {
            throw ValidationEchouee.surLeChamp("identite", INVALIDE);
        }
        valeur = valeur.strip();
    }

    /** Nom de connexion du compte rattaché : l'identité elle-même. */
    public NomCompteOdbc nom() {
        return new NomCompteOdbc(valeur);
    }
}
