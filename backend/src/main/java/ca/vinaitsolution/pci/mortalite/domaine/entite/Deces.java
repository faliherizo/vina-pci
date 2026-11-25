package ca.vinaitsolution.pci.mortalite.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Décès d'un patient (ST-22, ADR 0034) : installation, date, cause et imputabilité, déclarés par une personne. Une déclaration
 * erronée est retirée, jamais effacée (EF-018) ; un décès retiré ne compte plus.
 */
public final class Deces {

    private final Identite identite;
    private final Constat constat;
    private final Signature declaration;
    private Optional<Signature> retrait;

    /** Identifiant, tenant et patient. */
    public record Identite(DecesId id, LocataireId locataire, PatientRef patient) {
        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(patient, "patient");
        }
    }

    /** Ce qui est constaté : où, quand, pourquoi et le lien avec l'infection. */
    public record Constat(InstallationRef installation, LocalDate date, Cause cause, Imputabilite imputabilite) {
        public Constat {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(cause, "cause");
            Objects.requireNonNull(imputabilite, "imputabilite");
        }
    }

    public Deces(Identite identite, Constat constat, Signature declaration, Optional<Signature> retrait) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.constat = Objects.requireNonNull(constat, "constat");
        this.declaration = Objects.requireNonNull(declaration, "declaration");
        this.retrait = Objects.requireNonNull(retrait, "retrait");
    }

    public static Deces declarer(Identite identite, Constat constat, Signature declaration) {
        return new Deces(identite, constat, declaration, Optional.empty());
    }

    public void retirer(Signature signature) {
        if (retrait.isPresent()) {
            throw new DecesDejaRetire();
        }
        retrait = Optional.of(Objects.requireNonNull(signature, "signature"));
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

    public Signature declaration() {
        return declaration;
    }

    public Optional<Signature> retrait() {
        return retrait;
    }
}
