package ca.vinaitsolution.pci.exposition.domaine.service;

import ca.vinaitsolution.pci.exposition.domaine.valeur.Cumul;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denombrements;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ModeDenombrement;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Dénominateurs des types désignés (règle 4) : jours-exposition ou nombre d'expositions selon le mode du tenant ; zéro sans cumul. */
public final class CalculDenominateurs {

    private CalculDenominateurs() {
    }

    public static List<Denominateur> calculer(Denombrements denombrements, Collection<Cumul> cumuls) {
        Map<ValeurRef, Cumul> parType = cumuls.stream().collect(Collectors.toMap(Cumul::type, Function.identity()));
        return denombrements.modes().entrySet().stream()
                .sorted(Comparator.comparing(entree -> entree.getKey().valeur()))
                .map(entree -> new Denominateur(entree.getKey(), entree.getValue(), valeur(entree.getValue(),
                        parType.getOrDefault(entree.getKey(), new Cumul(entree.getKey(), 0, 0)))))
                .toList();
    }

    private static long valeur(ModeDenombrement mode, Cumul cumul) {
        return mode == ModeDenombrement.JOURS ? cumul.jours() : cumul.debuts();
    }
}
