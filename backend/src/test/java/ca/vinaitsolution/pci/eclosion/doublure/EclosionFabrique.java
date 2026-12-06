package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasObserve;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Cloture;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.NumeroEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.SystemeSource;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.ValeurRef;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Éclosions de test : gastroentérite à Hull, ouverte le 1er mars 2026. */
public final class EclosionFabrique {

    public static final ValeurRef COURTE_DUREE = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000006a1"));
    public static final ValeurRef NOROVIRUS = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000006b1"));
    public static final ValeurRef ISOLEMENT = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000006c1"));
    public static final ValeurRef GASTRO = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000006d1"));
    public static final InstallationRef HULL = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000601"));
    public static final InstallationRef GATINEAU = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000602"));
    public static final LocalDate DEBUT = LocalDate.parse("2026-03-01");
    public static final Instant MAINTENANT = Instant.parse("2026-03-12T14:00:00Z");
    public static final Signature CONSEILLERE = new Signature(new Acteur("conseillere-1"), MAINTENANT);
    public static final SystemeSource SPI = new SystemeSource("SPI");

    private EclosionFabrique() {
    }

    public static Eclosion eclosion(LocataireId locataire) {
        return Eclosion.ouvrir(new Eclosion.Identite(new EclosionId(UUID.randomUUID()), locataire),
                new Eclosion.Ouverture(new NumeroEclosion("ECL-" + UUID.randomUUID().toString().substring(0, 8)), COURTE_DUREE,
                        Optional.of(NOROVIRUS), DEBUT, CONSEILLERE, Optional.empty()), perimetre(HULL));
    }

    /** Éclosion reprise du système source SPI (ST-50), clôturée à cette fin ou encore ouverte. */
    public static Eclosion reprise(LocataireId locataire, Optional<LocalDate> fin) {
        return Eclosion.reprendre(new Eclosion.Identite(new EclosionId(UUID.randomUUID()), locataire),
                new Eclosion.Ouverture(new NumeroEclosion("SPI-" + UUID.randomUUID().toString().substring(0, 8)), COURTE_DUREE,
                        Optional.empty(), DEBUT, CONSEILLERE, Optional.of(SPI)), perimetre(HULL),
                fin.map(jour -> new Cloture(jour, CONSEILLERE)));
    }

    public static Eclosion.Perimetre perimetre(InstallationRef lieu) {
        return new Eclosion.Perimetre(Set.of(lieu), Set.of(ISOLEMENT));
    }

    public static Rattachement rattachement(CasRef cas) {
        return new Rattachement(cas, "Même unité, même semaine", CONSEILLERE);
    }

    public static CasObserve cas(InstallationRef installation, LocalDate debut) {
        return new CasObserve(new CasRef(UUID.randomUUID()), GASTRO, Optional.of(installation), debut);
    }
}
