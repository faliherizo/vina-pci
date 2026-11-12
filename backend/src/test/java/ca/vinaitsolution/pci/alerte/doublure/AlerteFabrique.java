package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Portages et alertes de test : EPC chez un patient, mouvements vers l'installation de Hull. */
public final class AlerteFabrique {

    public static final ValeurRef EPC = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000005a1"));
    public static final ValeurRef NEGATIVATION = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000005b1"));
    public static final InstallationRef HULL = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000501"));
    public static final LocalDate DEBUT = LocalDate.parse("2026-10-01");
    public static final Instant MAINTENANT = Instant.parse("2026-11-02T14:00:00Z");
    public static final Signature CONSEILLERE = new Signature(new Acteur("conseillere-1"), MAINTENANT);

    private AlerteFabrique() {
    }

    public static Portage portage(LocataireId locataire, PatientRef patient) {
        return Portage.declarer(new PortageId(UUID.randomUUID()), locataire, new Portage.Declaration(patient, EPC, DEBUT,
                Optional.of(new CasRef(UUID.randomUUID())), CONSEILLERE));
    }

    public static LeveePortage levee(LocalDate fin) {
        return new LeveePortage(fin, NEGATIVATION, CONSEILLERE);
    }

    public static MouvementRef mouvement(LocalDateTime moment) {
        return new MouvementRef(new SejourRef(UUID.randomUUID()), HULL, "ADMISSION", moment);
    }

    public static Alerte alerte(Portage portage, MouvementRef mouvement) {
        return Alerte.emettre(new Alerte.Emission(new AlerteId(UUID.randomUUID()), portage.locataire(), MAINTENANT), portage,
                mouvement);
    }
}
