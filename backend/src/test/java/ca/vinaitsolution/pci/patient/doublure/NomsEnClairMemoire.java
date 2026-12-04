package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.NomsEnClair;
import ca.vinaitsolution.pci.patient.application.vue.NomEnClairVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Noms en clair en mémoire, par tenant ; un nom protégé quitte la liste et sa forme protégée est retenue. */
public final class NomsEnClairMemoire implements NomsEnClair {

    private final Map<LocataireId, Map<PatientId, NomPatient>> enClair = new HashMap<>();
    private final Map<PatientId, NomProtege> proteges = new HashMap<>();

    public NomsEnClairMemoire avec(LocataireId locataire, PatientId patient, NomPatient nom) {
        enClair.computeIfAbsent(locataire, cle -> new LinkedHashMap<>()).put(patient, nom);
        return this;
    }

    @Override
    public List<NomEnClairVue> lot(LocataireId locataire, int taille) {
        return enClair.getOrDefault(locataire, Map.of()).entrySet().stream().limit(taille)
                .map(entree -> new NomEnClairVue(entree.getKey(), entree.getValue())).toList();
    }

    @Override
    public void proteger(LocataireId locataire, PatientId patient, NomProtege nom) {
        enClair.getOrDefault(locataire, new HashMap<>()).remove(patient);
        proteges.put(patient, nom);
    }

    public Map<PatientId, NomProtege> proteges() {
        return Map.copyOf(proteges);
    }
}
