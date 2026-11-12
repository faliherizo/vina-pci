package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Expositions de test : ventilation mécanique et intervention à Hull, mars 2026. */
public final class ExpositionFabrique {

    public static final ValeurRef VENTILATEUR = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000007a1"));
    public static final ValeurRef INTERVENTION = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000007a2"));
    public static final InstallationRef HULL = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000701"));
    public static final Instant MAINTENANT = Instant.parse("2026-03-20T14:00:00Z");
    public static final Signature CONSEILLERE = new Signature(new Acteur("conseillere-1"), MAINTENANT);

    private ExpositionFabrique() {
    }

    public static Exposition exposition(LocataireId locataire, ValeurRef type, LocalDateTime debut) {
        return Exposition.declarer(new Exposition.Identite(new ExpositionId(UUID.randomUUID()), locataire),
                new Exposition.Declaration(new PatientRef(UUID.randomUUID()), type, HULL, debut,
                        new Exposition.Origine(Provenance.SAISIE, CONSEILLERE)));
    }

    public static Exposition.Retrait retrait(LocalDateTime fin) {
        return new Exposition.Retrait(fin, CONSEILLERE);
    }
}
