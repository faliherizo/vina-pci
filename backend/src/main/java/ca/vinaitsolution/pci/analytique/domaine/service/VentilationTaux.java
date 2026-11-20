package ca.vinaitsolution.pci.analytique.domaine.service;

import ca.vinaitsolution.pci.analytique.domaine.valeur.LigneVentilee;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Taux;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Regroupe numérateurs et dénominateurs par valeur d'axe (ST-16 b, règles 9 et 10) : une ligne par valeur présente d'un côté ou de
 * l'autre (une valeur sans cas a un taux nul, une valeur sans patients-jours un taux non calculable), triées par clé. Les cas sans
 * valeur forment la ligne « Non attribué », comptée à part par l'appelant.
 */
public final class VentilationTaux {

    private VentilationTaux() {
    }

    public static List<LigneVentilee> ventiler(Map<String, Long> numerateurs, Map<String, Long> denominateurs, int multiplicateur) {
        TreeSet<String> cles = new TreeSet<>(numerateurs.keySet());
        cles.addAll(denominateurs.keySet());
        return cles.stream().map(cle -> new LigneVentilee(cle, new Taux(numerateurs.getOrDefault(cle, 0L),
                denominateurs.getOrDefault(cle, 0L), multiplicateur))).toList();
    }
}
