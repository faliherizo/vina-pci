package ca.vinaitsolution.pci.laboratoire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;

import java.util.List;
import java.util.Set;

/** Répertoire des patients réduit à l'existence (écart E-10) : seuls les patients donnés existent, dans tout tenant. */
public record PatientsConnus(Set<String> connus) implements RepertoirePatients {

    @Override
    public List<String> rapprocher(LocataireId locataire, String codeType, String valeur) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String inscrire(LocataireId locataire, PatientSourceVue patient) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean existe(LocataireId locataire, String patientId) {
        return connus.contains(patientId);
    }
}
