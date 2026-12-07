package ca.vinaitsolution.pci.parcours.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.exception.RendezVousAutrePatient;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.StatutRendezVous;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Rendez-vous d'un usager en clinique, reçu d'un système source (ST-51, eRDV, {@code SIU}). Chaque changement effectif
 * (planification, annulation, reprise d'un rendez-vous annulé) fait une nouvelle version ; un porteur attendu n'est signalé qu'une
 * fois par version, et seulement pour un rendez-vous prévu et à venir. Un rendez-vous n'est pas un acte (ADR 0051).
 */
public final class RendezVous {

    private final RendezVousId id;
    private final LocataireId locataire;
    private final Origine origine;
    private Planification planification;
    private StatutRendezVous statut;
    private int version;
    private Optional<Integer> versionSignalee;

    /** Patient attendu et identité du rendez-vous chez la source : fixés à la création. */
    public record Origine(PatientRef patient, ReferenceRendezVous reference) {

        public Origine {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(reference, "reference");
        }
    }

    /** État modifiable : planification, statut, version courante (≥ 1) et dernière version signalée. */
    public record Etat(Planification planification, StatutRendezVous statut, int version, Optional<Integer> versionSignalee) {

        public Etat {
            Objects.requireNonNull(planification, "planification");
            Objects.requireNonNull(statut, "statut");
            Objects.requireNonNull(versionSignalee, "versionSignalee");
        }
    }

    public RendezVous(RendezVousId id, LocataireId locataire, Origine origine, Etat etat) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.origine = Objects.requireNonNull(origine, "origine");
        Objects.requireNonNull(etat, "etat");
        this.planification = etat.planification();
        this.statut = etat.statut();
        this.version = etat.version();
        this.versionSignalee = etat.versionSignalee();
    }

    /** Premier message reçu de ce rendez-vous : version 1, prévu. */
    public static RendezVous planifier(RendezVousId id, LocataireId locataire, Origine origine, Planification planification) {
        return new RendezVous(id, locataire, origine, new Etat(planification, StatutRendezVous.PREVU, 1, Optional.empty()));
    }

    /** S12, S13, S14 : nouvelle version si la planification change ou si le rendez-vous était annulé ; faux sinon. */
    public boolean planifier(PatientRef patient, Planification nouvelle) {
        exigerPatient(patient);
        Objects.requireNonNull(nouvelle, "nouvelle");
        if (statut == StatutRendezVous.PREVU && planification.equals(nouvelle)) {
            return false;
        }
        planification = nouvelle;
        statut = StatutRendezVous.PREVU;
        version++;
        return true;
    }

    /** S15 : nouvelle version, sauf s'il était déjà annulé. */
    public boolean annuler(PatientRef patient) {
        exigerPatient(patient);
        if (statut == StatutRendezVous.ANNULE) {
            return false;
        }
        statut = StatutRendezVous.ANNULE;
        version++;
        return true;
    }

    /**
     * Signale la version courante d'un rendez-vous prévu et à venir (aujourd'hui compris : la clinique peut encore être prévenue) ;
     * faux si elle l'est déjà ou si le rendez-vous ne s'y prête pas.
     */
    public boolean signaler(LocalDate aujourdhui) {
        if (statut != StatutRendezVous.PREVU || planification.debut().toLocalDate().isBefore(aujourdhui) || estPorteurAttendu()) {
            return false;
        }
        versionSignalee = Optional.of(version);
        return true;
    }

    /** La version courante a été signalée (et le rendez-vous n'a pas changé depuis). */
    public boolean estPorteurAttendu() {
        return versionSignalee.filter(signalee -> signalee == version).isPresent();
    }

    private void exigerPatient(PatientRef patient) {
        if (!origine.patient().equals(patient)) {
            throw new RendezVousAutrePatient();
        }
    }

    public RendezVousId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Origine origine() {
        return origine;
    }

    public Etat etat() {
        return new Etat(planification, statut, version, versionSignalee);
    }
}
