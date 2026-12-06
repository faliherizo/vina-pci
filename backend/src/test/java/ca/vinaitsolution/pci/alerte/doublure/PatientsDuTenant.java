package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Répertoire des patients réduit à l'existence, propre à chaque tenant comme le répertoire réel sous la RLS (ST-47, API1). */
public final class PatientsDuTenant implements RepertoirePatients {

    private final Map<LocataireId, Set<String>> patients = new HashMap<>();

    public void inscrit(LocataireId locataire, UUID patient) {
        patients.computeIfAbsent(locataire, tenant -> new HashSet<>()).add(patient.toString());
    }

    @Override
    public boolean existe(LocataireId locataire, String patientId) {
        return patients.getOrDefault(locataire, Set.of()).contains(patientId);
    }

    @Override
    public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
        return List.of();
    }

    @Override
    public String inscrire(LocataireId locataire, PatientSourceVue patient) {
        throw new UnsupportedOperationException("hors du contrat de reprise");
    }
}
