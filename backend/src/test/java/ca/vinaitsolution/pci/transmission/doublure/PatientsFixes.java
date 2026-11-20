package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Données de déclaration fixées par le test (module patient) : par défaut, le patient de la fabrique est complet. */
public final class PatientsFixes implements DonneesDeclarationPatient {

    public static final DonneesDeclarationVue COMPLET = new DonneesDeclarationVue(Optional.of("D-1001"), LocalDate.of(1949, 9, 23),
            Optional.of("F"));

    public static final PatientTransmis PATIENT_TRANSMIS = new PatientTransmis("D-1001", LocalDate.of(1949, 9, 23), "F");

    private final Map<UUID, DonneesDeclarationVue> donnees = new HashMap<>(Map.of(TransmissionFabrique.PATIENT, COMPLET));

    public void fixer(UUID patient, DonneesDeclarationVue vue) {
        donnees.put(patient, vue);
    }

    public void oublier(UUID patient) {
        donnees.remove(patient);
    }

    @Override
    public Optional<DonneesDeclarationVue> donnees(LocataireId locataire, String patient, Optional<String> installation) {
        return Optional.ofNullable(donnees.get(UUID.fromString(patient)));
    }
}
