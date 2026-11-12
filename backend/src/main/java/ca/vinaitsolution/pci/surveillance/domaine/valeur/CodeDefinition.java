package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.regex.Pattern;

/** Code d'une définition, unique dans le tenant (ST-03, règle 5). */
public record CodeDefinition(String valeur) {

    static final String INVALIDE = "surveillance.definition.code-invalide";
    private static final Pattern FORMAT = Pattern.compile("[a-z0-9][a-z0-9-]{0,39}");

    public CodeDefinition {
        if (valeur == null || !FORMAT.matcher(valeur).matches()) {
            throw ValidationEchouee.surLeChamp("code", INVALIDE);
        }
    }
}
