package ca.vinaitsolution.pci.exposition.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionDejaRetiree;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Exposition d'un patient (ST-03 bis, règles 1 et 2 ; EF-003) : un dispositif, une intervention ou une séance, d'un type du
 * catalogue désigné, dans une installation ; retirée une seule fois, jamais supprimée (EF-018).
 */
public final class Exposition {

    static final String FIN_ANTERIEURE = "exposition.fin-anterieure";

    private final Identite identite;
    private final Declaration declaration;
    private Optional<Retrait> retrait;
    private PrecisionsIntervention precisions = PrecisionsIntervention.AUCUNE;

    public record Identite(ExpositionId id, LocataireId locataire) {

        public Identite {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
        }
    }

    /** Patient, type, installation, début, provenance et signature. */
    public record Declaration(PatientRef patient, ValeurRef type, InstallationRef installation, LocalDateTime debut,
                              Origine origine) {

        public Declaration {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(origine, "origine");
        }
    }

    /** Provenance et signature de la déclaration. */
    public record Origine(Provenance provenance, Signature signature) {

        public Origine {
            Objects.requireNonNull(provenance, "provenance");
            Objects.requireNonNull(signature, "signature");
        }
    }

    /** Fin de l'exposition et signature du retrait. */
    public record Retrait(LocalDateTime fin, Signature signature) {

        public Retrait {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(signature, "signature");
        }
    }

    /** ST-21 : précisions de l'intervention (chirurgien, type de chirurgie), fixées à la déclaration. */
    public void preciser(PrecisionsIntervention nouvelles) {
        precisions = Objects.requireNonNull(nouvelles, "nouvelles");
    }

    public PrecisionsIntervention precisions() {
        return precisions;
    }

    public Exposition(Identite identite, Declaration declaration, Optional<Retrait> retrait) {
        this.identite = Objects.requireNonNull(identite, "identite");
        this.declaration = Objects.requireNonNull(declaration, "declaration");
        this.retrait = Objects.requireNonNull(retrait, "retrait");
    }

    public static Exposition declarer(Identite identite, Declaration declaration) {
        return new Exposition(identite, declaration, Optional.empty());
    }

    /** Retire l'exposition une seule fois, à une fin qui ne précède pas son début (règle 2, CA-2). */
    public void retirer(Retrait nouveau) {
        if (retrait.isPresent()) {
            throw new ExpositionDejaRetiree();
        }
        if (nouveau.fin().isBefore(declaration.debut())) {
            throw ValidationEchouee.surLeChamp("fin", FIN_ANTERIEURE);
        }
        retrait = Optional.of(nouveau);
    }

    /** Jours-exposition dans la période, selon la convention de la règle 4. */
    public long joursDans(Periode periode) {
        return periode.joursCouverts(declaration.debut().toLocalDate(), retrait.map(fin -> fin.fin().toLocalDate()));
    }

    public boolean commenceDans(Periode periode) {
        return periode.contient(declaration.debut().toLocalDate());
    }

    public Optional<LocalDate> finLe() {
        return retrait.map(fin -> fin.fin().toLocalDate());
    }

    public ExpositionId id() {
        return identite.id();
    }

    public LocataireId locataire() {
        return identite.locataire();
    }

    public Declaration declaration() {
        return declaration;
    }

    public Optional<Retrait> retrait() {
        return retrait;
    }
}
