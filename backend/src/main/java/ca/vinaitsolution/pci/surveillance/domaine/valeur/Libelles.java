package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Map;

/** Libellés par langue : fr-CA obligatoire, autres langues facultatives, 1 à 120 caractères chacun (règle commune du projet). */
public record Libelles(Map<String, String> parLangue) {

    static final String INVALIDES = "surveillance.definition.libelles-invalides";
    private static final int LONGUEUR = 120;

    public Libelles {
        parLangue = Map.copyOf(parLangue);
        boolean estInvalide = !parLangue.containsKey("fr-CA") || parLangue.values().stream()
                .anyMatch(libelle -> libelle.isBlank() || libelle.length() > LONGUEUR);
        if (estInvalide) {
            throw ValidationEchouee.surLeChamp("libelles", INVALIDES);
        }
    }
}
