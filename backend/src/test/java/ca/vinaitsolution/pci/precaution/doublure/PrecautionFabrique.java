package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;

import java.time.LocalDateTime;
import java.util.UUID;

/** Précautions de test : précautions contact pour colonisation, déclarées le 2026-11-02 à 09:00. */
public final class PrecautionFabrique {

    public static final LocalDateTime DEBUT = LocalDateTime.parse("2026-11-02T09:00");
    public static final ValeurRef CONTACT = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000c1"));
    public static final ValeurRef COLONISATION = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000c2"));
    public static final ValeurRef NEGATIVATION = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000c3"));

    private PrecautionFabrique() {
    }

    public static Declaration declaration(PatientRef patient, InstallationRef installation, LocalDateTime debut) {
        return new Declaration(patient, installation, new Declaration.Motivation(CONTACT, COLONISATION), debut);
    }

    public static Precaution precaution(LocataireId locataire, PatientRef patient, InstallationRef installation) {
        return Precaution.declarer(new PrecautionId(UUID.randomUUID()), locataire, declaration(patient, installation, DEBUT));
    }
}
