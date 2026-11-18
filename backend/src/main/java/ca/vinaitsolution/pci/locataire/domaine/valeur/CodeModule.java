package ca.vinaitsolution.pci.locataire.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.regex.Pattern;

/** Code d'un module fonctionnel (celui de son paquet, ADR 0019) : minuscules seulement. */
public record CodeModule(String valeur) implements Comparable<CodeModule> {

    static final String INCONNU = "locataire.module-inconnu";
    private static final Pattern FORME = Pattern.compile("[a-z]{2,40}");

    public CodeModule {
        if (valeur == null || !FORME.matcher(valeur).matches()) {
            throw ValidationEchouee.surLeChamp("inactifs", INCONNU);
        }
    }

    @Override
    public int compareTo(CodeModule autre) {
        return valeur.compareTo(autre.valeur);
    }
}
