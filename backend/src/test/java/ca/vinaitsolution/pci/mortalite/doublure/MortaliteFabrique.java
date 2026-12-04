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
import java.util.Optional;
import java.util.UUID;

/** Décès de test (ST-22, ST-34). */
public final class MortaliteFabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-11-02T14:00:00Z");
    public static final Signature CONSEILLERE = new Signature(new Acteur("conseillere-1"), MAINTENANT);
    public static final Cause CAUSE = new Cause("Choc septique");
    public static final Signature CLINIBASE = new Signature(new Acteur("hl7:CLINIBASE"), MAINTENANT);

    private MortaliteFabrique() {
    }

    public static Deces deces(LocataireId locataire, UUID patient, UUID installation, LocalDate date) {
        return Deces.declarer(new Deces.Identite(new DecesId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new Deces.Constat(new InstallationRef(installation), date, Optional.of(CAUSE), Imputabilite.ATTRIBUABLE), CONSEILLERE);
    }

    /** Décès reçu de l'ADT sans cause (ST-34). */
    public static Deces recu(LocataireId locataire, UUID patient, UUID installation, LocalDate date) {
        return Deces.recevoir(new Deces.Identite(new DecesId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new Deces.Reception(new InstallationRef(installation), date, Optional.empty()), CLINIBASE);
    }
}
