package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Rendez-vous de test (ST-51) : reçus d'eRDV, en clinique d'orthopédie de Hull, le 2026-11-10 à 09:00. */
public final class RendezVousFabrique {

    public static final String SOURCE = "ERDV";
    public static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-02");
    public static final LocalDateTime DEBUT = LocalDateTime.parse("2026-11-10T09:00");
    public static final InstallationRef HULL = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000511"));

    private RendezVousFabrique() {
    }

    public static Planification planification(LocalDateTime debut) {
        return new Planification(debut, HULL, Optional.of("CLIN-ORTHO"));
    }

    public static RendezVous.Origine origine(PatientRef patient, String identifiant) {
        return new RendezVous.Origine(patient, new ReferenceRendezVous(SOURCE, identifiant));
    }

    public static RendezVous rendezVous(LocataireId locataire, PatientRef patient, Planification planification) {
        return RendezVous.planifier(new RendezVousId(UUID.randomUUID()), locataire,
                origine(patient, "RDV-" + UUID.randomUUID().toString().substring(0, 8)), planification);
    }
}
