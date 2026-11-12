package ca.vinaitsolution.pci.eclosion.domaine.service;

import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasObserve;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.RegleSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ReglesSignal;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SignalRegroupement;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Signal de regroupement (ST-06, CA-1) : par règle, compte par installation les cas du programme non rattachés dont la date de
 * début tombe dans la fenêtre se terminant aujourd'hui. Il propose une investigation, il ne crée jamais d'éclosion (règle 2).
 */
public final class DetecteurRegroupements {

    private DetecteurRegroupements() {
    }

    public static List<SignalRegroupement> detecter(ReglesSignal regles, Collection<CasObserve> cas, Set<CasRef> rattaches,
                                                    LocalDate aujourdhui) {
        List<CasObserve> libres = cas.stream().filter(observe -> !rattaches.contains(observe.cas())).toList();
        return regles.regles().stream().flatMap(regle -> signaux(regle, libres, aujourdhui)).toList();
    }

    private static Stream<SignalRegroupement> signaux(RegleSignal regle, List<CasObserve> libres, LocalDate aujourdhui) {
        LocalDate depuis = aujourdhui.minusDays(regle.fenetreJours() - 1L);
        Map<InstallationRef, List<CasRef>> parInstallation = libres.stream()
                .filter(observe -> observe.programme().equals(regle.programme()) && observe.installation().isPresent())
                .filter(observe -> !observe.debut().isBefore(depuis) && !observe.debut().isAfter(aujourdhui))
                .sorted(Comparator.comparing(CasObserve::debut).thenComparing(observe -> observe.cas().valeur()))
                .collect(Collectors.groupingBy(observe -> observe.installation().orElseThrow(),
                        () -> new TreeMap<>(Comparator.comparing(InstallationRef::valeur)),
                        Collectors.mapping(CasObserve::cas, Collectors.toList())));
        return parInstallation.entrySet().stream().filter(groupe -> groupe.getValue().size() >= regle.seuil())
                .map(groupe -> new SignalRegroupement(regle, groupe.getKey(), groupe.getValue()));
    }
}
