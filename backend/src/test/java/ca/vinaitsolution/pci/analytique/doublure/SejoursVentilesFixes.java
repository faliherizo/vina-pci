package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceAxeVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Attributs et présences des séjours, fixés par le test (ST-16 b) : sans égard au tenant ni à la période. */
public final class SejoursVentilesFixes implements VentilationSejours {

    private final Map<AxeSejourVue, Map<UUID, ValeurAxeVue>> valeurs = new HashMap<>();
    private final Map<AxeSejourVue, List<PresenceAxeVue>> presences = new HashMap<>();

    public void valeur(AxeSejourVue axe, UUID sejour, ValeurAxeVue valeur) {
        valeurs.computeIfAbsent(axe, cle -> new HashMap<>()).put(sejour, valeur);
    }

    public void presence(AxeSejourVue axe, ValeurAxeVue valeur, long patientsJours) {
        presences.computeIfAbsent(axe, cle -> new ArrayList<>()).add(new PresenceAxeVue(valeur, patientsJours));
    }

    @Override
    public Map<UUID, ValeurAxeVue> valeurs(LocataireId locataire, AxeSejourVue axe, Set<UUID> sejours) {
        return valeurs.getOrDefault(axe, Map.of()).entrySet().stream().filter(entree -> sejours.contains(entree.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    @Override
    public List<PresenceAxeVue> patientsJours(LocataireId locataire, AxeSejourVue axe, PeriodePresenceVue periode) {
        return List.copyOf(presences.getOrDefault(axe, List.of()));
    }
}
