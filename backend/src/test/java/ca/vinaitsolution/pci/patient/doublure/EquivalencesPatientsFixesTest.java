package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;

import java.util.UUID;

/** Contrat du port publié EquivalencesPatients sur la doublure offerte aux modules consommateurs. */
class EquivalencesPatientsFixesTest implements EquivalencesPatientsContrat {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final EquivalencesPatientsFixes equivalences = new EquivalencesPatientsFixes();

    @Override
    public EquivalencesPatients equivalences() {
        return equivalences;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public String dossier() {
        return UUID.randomUUID().toString();
    }

    @Override
    public void fusionner(String survivant, String absorbe) {
        equivalences.fusionner(locataire, survivant, absorbe);
    }
}
