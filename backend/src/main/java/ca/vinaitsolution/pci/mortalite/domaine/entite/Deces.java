package ca.vinaitsolution.pci.mortalite.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Décès d'un patient (ST-22, ADR 0034) : installation, date, cause et imputabilité, déclarés par une personne ou reçus de l'ADT
 * (ST-34, ADR 0044). L'ADT fait foi pour la date, la saisie pour la cause et l'imputabilité ; une date saisie remplacée par l'ADT
 * est conservée, jamais écrasée en silence. Une déclaration erronée est retirée, jamais effacée (EF-018) ; un décès retiré ne compte
 * plus.
 */
public final class Deces {

    private final Identite identite;
    private Constat constat;
    private Origine origine;
    private final Signature declaration;
    private Optional<Signature> modification;
    private Optional<Signature> retrait;

    /** Identifiant, tenant et patient. */
    public record Identite(DecesId id, LocataireId locataire, PatientRef patient) {
        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(patient, "patient");
        }
    }

    /** Ce qui est constaté : où, quand, pourquoi (à compléter si l'ADT ne la transmet pas) et le lien avec l'infection. */
    public record Constat(InstallationRef installation, LocalDate date, Optional<Cause> cause, Imputabilite imputabilite) {
        public Constat {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(cause, "cause");
            Objects.requireNonNull(imputabilite, "imputabilite");
        }
    }

    /** Provenance de la date et de la cause, et date saisie que l'ADT a remplacée (R-6). */
    public record Origine(Provenance date, Optional<Provenance> cause, Optional<LocalDate> dateSaisieRemplacee) {
        public Origine {
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(cause, "cause");
            Objects.requireNonNull(dateSaisieRemplacee, "dateSaisieRemplacee");
        }
    }

    /** Décès transmis par l'ADT : installation du séjour, date et cause éventuelle. */
    public record Reception(InstallationRef installation, LocalDate date, Optional<Cause> cause) {
        public Reception {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(cause, "cause");
        }
    }

    /** Déclaration (ou réception), dernière modification et retrait éventuels. */
    public record Suivi(Signature declaration, Optional<Signature> modification, Optional<Signature> retrait) {
        public Suivi {
            Objects.requireNonNull(declaration, "declaration");
            Objects.requireNonNull(modification, "modification");
            Objects.requireNonNull(retrait, "retrait");
        }

        static Suivi declare(Signature declaration) {
            return new Suivi(declaration, Optional.empty(), Optional.empty());
        }
    }

    public Deces(Identite identite, Constat constat, Origine origine, Suivi suivi) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.constat = Objects.requireNonNull(constat, "constat");
        this.origine = Objects.requireNonNull(origine, "origine");
        this.declaration = Objects.requireNonNull(suivi, "suivi").declaration();
        this.modification = suivi.modification();
        this.retrait = suivi.retrait();
    }

    /** Décès saisi dans la fiche (ST-22) : la cause est requise à la saisie. */
    public static Deces declarer(Identite identite, Constat constat, Signature declaration) {
        Optional<Provenance> cause = constat.cause().map(present -> Provenance.SAISIE);
        return new Deces(identite, constat, new Origine(Provenance.SAISIE, cause, Optional.empty()), Suivi.declare(declaration));
    }

    /** Décès reçu de l'ADT (R-5) : imputabilité indéterminée jusqu'à la revue de mortalité. */
    public static Deces recevoir(Identite identite, Reception reception, Signature emetteur) {
        Optional<Provenance> cause = reception.cause().map(presente -> Provenance.INTERFACE);
        return new Deces(identite, new Constat(reception.installation(), reception.date(), reception.cause(), Imputabilite.INDETERMINEE),
                new Origine(Provenance.INTERFACE, cause, Optional.empty()), Suivi.declare(emetteur));
    }

    /**
     * Applique un décès reçu de nouveau (R-6, R-7) : la date reçue fait foi, une date saisie différente est conservée ; une cause
     * reçue ne remplace jamais une cause saisie. Vrai si quelque chose a changé ; un message identique est sans effet.
     */
    public boolean recevoirDeNouveau(LocalDate date, Optional<Cause> cause, Signature emetteur) {
        exigerActif();
        boolean dateChange = !date.equals(constat.date()) || origine.date() == Provenance.SAISIE;
        boolean causeChange = cause.isPresent() && !origine.cause().equals(Optional.of(Provenance.SAISIE))
                && !cause.equals(constat.cause());
        if (!dateChange && !causeChange) {
            return false;
        }
        Optional<LocalDate> remplacee = estSaisieDifferente(date) ? Optional.of(constat.date()) : origine.dateSaisieRemplacee();
        constat = new Constat(constat.installation(), date, causeChange ? cause : constat.cause(), constat.imputabilite());
        origine = new Origine(Provenance.INTERFACE, causeChange ? Optional.of(Provenance.INTERFACE) : origine.cause(), remplacee);
        modification = Optional.of(Objects.requireNonNull(emetteur, "emetteur"));
        return true;
    }

    /** Complète la cause et l'imputabilité par la saisie (R-8) ; la date ne change pas. */
    public void completer(Cause cause, Imputabilite imputabilite, Signature signature) {
        exigerActif();
        constat = new Constat(constat.installation(), constat.date(), Optional.of(cause), imputabilite);
        origine = new Origine(origine.date(), Optional.of(Provenance.SAISIE), origine.dateSaisieRemplacee());
        modification = Optional.of(Objects.requireNonNull(signature, "signature"));
    }

    public void retirer(Signature signature) {
        exigerActif();
        retrait = Optional.of(Objects.requireNonNull(signature, "signature"));
    }

    private boolean estSaisieDifferente(LocalDate date) {
        return origine.date() == Provenance.SAISIE && !date.equals(constat.date());
    }

    private void exigerActif() {
        if (retrait.isPresent()) {
            throw new DecesDejaRetire();
        }
    }

    public boolean estActif() {
        return retrait.isEmpty();
    }

    public DecesId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public PatientRef patient() {
        return identite.patient();
    }

    public Constat constat() {
        return constat;
    }

    public Origine origine() {
        return origine;
    }

    public Signature declaration() {
        return declaration;
    }

    public Optional<Signature> modification() {
        return modification;
    }

    public Optional<Signature> retrait() {
        return retrait;
    }
}
