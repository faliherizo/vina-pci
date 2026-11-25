package ca.vinaitsolution.pci.mortalite.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Décès de test (ST-22). */
public final class MortaliteFabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-11-02T14:00:00Z");
    public static final Signature CONSEILLERE = new Signature(new Acteur("conseillere-1"), MAINTENANT);
    public static final Cause CAUSE = new Cause("Choc septique");

    private MortaliteFabrique() {
    }

    public static Deces deces(LocataireId locataire, UUID patient, UUID installation, LocalDate date) {
        return Deces.declarer(new Deces.Identite(new DecesId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new Deces.Constat(new InstallationRef(installation), date, CAUSE, Imputabilite.ATTRIBUABLE), CONSEILLERE);
    }
}
