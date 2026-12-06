package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasNonModifiable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.TransitionInterdite;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Cas de surveillance (ST-02, ST-03) : détecté par une définition ou déclaré par une personne, jamais confirmé automatiquement
 * (règle 1). Sans décision, il est dans l'état initial du workflow en vigueur ; chaque décision fixe son état et incrémente sa
 * version, que toute écriture doit rappeler (CA-4).
 */
public final class Cas {

    private final Identite identite;
    private final Signalement signalement;
    private ConstatCas constat;
    private Suivi suivi;

    /** Qui : le cas, son tenant et son patient. */
    public record Identite(CasId id, LocataireId locataire, PatientRef patient) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(patient, "patient");
        }
    }

    /** D'où et quand : origine du cas et moment où il a été signalé. */
    public record Signalement(OrigineCas origine, Instant signaleLe) {

        public Signalement {
            Objects.requireNonNull(origine, "origine");
            Objects.requireNonNull(signaleLe, "signaleLe");
        }
    }

    /** État qu'un système source avait donné au cas, et la provenance de sa reprise (ST-49, ADR 0053). */
    public record Historique(ValeurRef etat, OrigineCas.Reprise origine) {

        public Historique {
            Objects.requireNonNull(etat, "etat");
            Objects.requireNonNull(origine, "origine");
        }
    }

    /** Où en est le cas : état fixé par la dernière décision (vide : état initial) et version. */
    public record Suivi(Optional<ValeurRef> etat, int version) {

        public static final Suivi INITIAL = new Suivi(Optional.empty(), 0);

        public Suivi {
            Objects.requireNonNull(etat, "etat");
        }
    }

    public Cas(Identite identite, Signalement signalement, ConstatCas constat, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.signalement = Objects.requireNonNull(signalement, "signalement");
        this.constat = Objects.requireNonNull(constat, "constat");
        this.suivi = Objects.requireNonNull(suivi, "suivi");
    }

    public static Cas detecter(Identite identite, ConstatCas constat, Evaluation.Application application, Instant le) {
        return new Cas(identite, new Signalement(new OrigineCas.Detection(application), le), constat, Suivi.INITIAL);
    }

    public static Cas declarer(Identite identite, ConstatCas constat, Acteur auteur, Instant le) {
        return new Cas(identite, new Signalement(new OrigineCas.Declaration(auteur), le), constat, Suivi.INITIAL);
    }

    /**
     * Reprend un cas historique d'un système source (ST-49, ADR 0053) : il naît dans l'état que ce système lui avait donné, en
     * version 0 et sans décision — la décision a été prise hors de la plateforme, aucune n'est inventée ni publiée.
     */
    public static Cas reprendre(Identite identite, ConstatCas constat, Historique historique, Instant le) {
        return new Cas(identite, new Signalement(historique.origine(), le), constat, new Suivi(Optional.of(historique.etat()), 0));
    }

    /** Applique une transition du workflow (règles 2 et 3) ; la version est vérifiée d'abord (CA-4), puis la transition (CA-2). */
    public DecisionCas decider(DecisionCas.Demande demande, ReglesWorkflow regles, int versionAttendue) {
        exigerVersion(versionAttendue);
        ValeurRef depart = etatCourant(regles);
        if (!regles.permet(depart, demande.arrivee())) {
            throw new TransitionInterdite();
        }
        suivi = new Suivi(Optional.of(demande.arrivee()), suivi.version() + 1);
        return new DecisionCas(demande.id(), identite.id(), new Transition(depart, demande.arrivee()), demande.motivation(),
                application());
    }

    /** Corrige un cas déclaré sans décision (règle 8, CA-6) ; l'acquisition et le séjour fixés à la création sont conservés (ADR 0025, 0027). */
    public void corriger(ConstatCas correction, int versionAttendue) {
        boolean estModifiable = signalement.origine() instanceof OrigineCas.Declaration && suivi.etat().isEmpty();
        if (!estModifiable) {
            throw new CasNonModifiable();
        }
        exigerVersion(versionAttendue);
        constat = Objects.requireNonNull(correction, "correction").rattacheComme(constat);
        suivi = new Suivi(suivi.etat(), suivi.version() + 1);
    }

    public ValeurRef etatCourant(ReglesWorkflow regles) {
        return suivi.etat().orElse(regles.etatInitial());
    }

    /** Version de définition appliquée, pour un cas détecté (règle 3). */
    public Optional<Evaluation.Application> application() {
        return signalement.origine() instanceof OrigineCas.Detection detection
                ? Optional.of(detection.application()) : Optional.empty();
    }

    private void exigerVersion(int versionAttendue) {
        if (versionAttendue != suivi.version()) {
            throw new VersionCasPerimee();
        }
    }

    public CasId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public Identite identite() {
        return identite;
    }

    public Signalement signalement() {
        return signalement;
    }

    public ConstatCas constat() {
        return constat;
    }

    public Suivi suivi() {
        return suivi;
    }
}
