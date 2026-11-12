package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Définitions de test : « SARM en hémoculture après 48 h », rédigée par une auteure, approuvée par une autre personne. */
public final class SurveillanceFabrique {

    public static final ValeurRef SARM = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000a1"));
    public static final ValeurRef HEMOCULTURE = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000b1"));
    public static final ValeurRef PROGRAMME = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000d1"));
    public static final Acteur AUTEURE = new Acteur("conseillere-1");
    public static final Acteur APPROBATRICE = new Acteur("conseillere-2");
    public static final LocalDateTime ADMISSION = LocalDateTime.parse("2026-02-20T08:00");

    private SurveillanceFabrique() {
    }

    public static Criteres sarmEnHemocultureApres48h() {
        return new Criteres(List.of(new Critere.Organisme(Set.of(SARM)), new Critere.Specimen(Set.of(HEMOCULTURE)),
                new Critere.DelaiAdmission(48)));
    }

    public static Definition definition(LocataireId locataire, String code) {
        return Definition.creer(new DefinitionId(UUID.randomUUID()), locataire, new Definition.Identite(new CodeDefinition(code),
                new Libelles(Map.of("fr-CA", "SARM nosocomial")), PROGRAMME));
    }

    /** Définition dont la version 1 est publiée avec effet au jour donné. */
    public static Definition publiee(LocataireId locataire, String code, LocalDate effetDu) {
        Definition definition = definition(locataire, code);
        definition.rediger(sarmEnHemocultureApres48h(), AUTEURE);
        definition.publier(effetDu, APPROBATRICE);
        return definition;
    }

    /** Hémoculture à SARM prélevée tant d'heures après l'admission. */
    public static FaitsResultat faits(long heuresApresAdmission) {
        return new FaitsResultat(new ResultatRef(UUID.randomUUID()), HEMOCULTURE, Set.of(SARM),
                ADMISSION.plusHours(heuresApresAdmission), Optional.of(ADMISSION));
    }
}
