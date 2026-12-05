package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Doublure du port publié des équivalences (ST-38 b) offerte aux modules consommateurs : fusions déclarées par le test, par tenant ;
 * même contrat observable que l'adaptateur réel.
 */
public final class EquivalencesPatientsFixes implements EquivalencesPatients {

    private record Cle(LocataireId locataire, String survivant) {
    }

    private final Map<Cle, List<String>> absorbes = new HashMap<>();

    public EquivalencesPatientsFixes fusionner(LocataireId locataire, String survivant, String absorbe) {
        absorbes.computeIfAbsent(new Cle(locataire, survivant), cle -> new ArrayList<>()).add(absorbe);
        return this;
    }

    @Override
    public List<String> dossiersReunis(LocataireId locataire, String patient) {
        List<String> reunis = new ArrayList<>(List.of(patient));
        for (int rang = 0; rang < reunis.size(); rang++) {
            reunis.addAll(absorbes.getOrDefault(new Cle(locataire, reunis.get(rang)), List.of()));
        }
        return List.copyOf(reunis);
    }
}
