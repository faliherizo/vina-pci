package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.time.Instant;
import java.util.UUID;

/** Fusions et défusions d'essai. */
public final class FusionsFabrique {

    public static final Instant APPLIQUEE_LE = Instant.parse("2026-12-04T15:00:00Z");
    public static final Instant DEFAITE_LE = Instant.parse("2026-12-05T09:30:00Z");

    private FusionsFabrique() {
    }

    public static FusionPatients fusion(LocataireId locataire, PatientId survivant, PatientId absorbe) {
        return FusionPatients.appliquer(locataire, new FusionId(UUID.randomUUID()), new FusionPatients.Parties(survivant, absorbe),
                new FusionPatients.Application(new OrigineFusion("ADT A40 MSG-0001"), APPLIQUEE_LE));
    }

    public static FusionPatients.Defusion defusion() {
        return new FusionPatients.Defusion(new Acteur("pilote-pci"), DEFAITE_LE, new MotifDefusion("Fusion erronée signalée par les archives"));
    }

    public static PatientId patient() {
        return new PatientId(UUID.randomUUID());
    }
}
