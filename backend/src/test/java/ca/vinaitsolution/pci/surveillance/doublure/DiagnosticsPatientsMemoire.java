package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Cas des patients lus sur les cas d'une {@link SurveillanceMemoire} : même contrat que l'adaptateur PostgreSQL. */
public final class DiagnosticsPatientsMemoire implements DiagnosticsPatients {

    private final SurveillanceMemoire memoire;

    public DiagnosticsPatientsMemoire(SurveillanceMemoire memoire) {
        this.memoire = memoire;
    }

    @Override
    public List<CasPatientVue> cas(LocataireId locataire, Set<UUID> patients, Periode periode, int borne) {
        return memoire.cas().stream().filter(cas -> cas.locataire().equals(locataire)
                        && patients.contains(cas.identite().patient().valeur())
                        && !cas.constat().debut().isBefore(periode.debut()) && !cas.constat().debut().isAfter(periode.fin()))
                .map(DiagnosticsPatientsMemoire::vue)
                .sorted(Comparator.comparing((CasPatientVue vue) -> vue.patientId().toString())
                        .thenComparing(Comparator.comparing(CasPatientVue::debut).reversed())
                        .thenComparing(vue -> vue.casId().toString()))
                .limit(borne).toList();
    }

    private static CasPatientVue vue(Cas cas) {
        return new CasPatientVue(cas.id().valeur(), cas.identite().patient().valeur(), cas.constat().programme().valeur(),
                cas.constat().debut(), cas.constat().acquisition().name());
    }
}
