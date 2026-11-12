package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Données de test du module analytique : aucune valeur figée dans le code de production. */
public final class AnalytiqueFabrique {

    public static final ValeurRef PROGRAMME = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000008d1"));
    public static final ValeurRef CONFIRME = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000008e2"));
    public static final ValeurRef VENTILATEUR = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000008f1"));
    public static final Acteur AUTEURE = new Acteur("conseillere-1");
    public static final Instant LE = Instant.parse("2026-11-12T13:00:00Z");

    private AnalytiqueFabrique() {
    }

    /** Cas confirmés du programme pour 1 000 patients-jours. */
    public static Formule formule() {
        return new Formule(PROGRAMME, Set.of(CONFIRME), new Denominateur.PatientsJours(), 1000);
    }

    public static Indicateur indicateur(LocataireId locataire, String code) {
        return Indicateur.creer(new Indicateur.Identite(new IndicateurId(UUID.randomUUID()), locataire, new CodeIndicateur(code)),
                Map.of("fr-CA", "SARM nosocomial", "en-CA", "Nosocomial MRSA"), formule(), new Signature(AUTEURE, LE));
    }
}
