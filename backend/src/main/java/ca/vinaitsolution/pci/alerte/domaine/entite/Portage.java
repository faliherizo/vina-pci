package ca.vinaitsolution.pci.alerte.domaine.entite;

import ca.vinaitsolution.pci.alerte.domaine.evenement.PortageSignale;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageDejaLeve;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Statut porteur d'un patient (ST-05, règle 1 ; EF-006) : porté par le patient, valable dans toutes les installations du tenant,
 * du début jusqu'à sa levée. Il peut citer le cas de surveillance qui le fonde.
 */
public final class Portage {

    static final String FIN_ANTERIEURE = "alerte.portage.fin-anterieure";

    private final PortageId id;
    private final LocataireId locataire;
    private final Declaration declaration;
    private Optional<LeveePortage> levee;

    /** Patient, agent du catalogue désigné, début, cas cité et signature de la déclaration. */
    public record Declaration(PatientRef patient, ValeurRef agent, LocalDate debut, Optional<CasRef> cas, Signature signature) {

        public Declaration {
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(agent, "agent");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(cas, "cas");
            Objects.requireNonNull(signature, "signature");
        }
    }

    public Portage(PortageId id, LocataireId locataire, Declaration declaration, Optional<LeveePortage> levee) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.declaration = Objects.requireNonNull(declaration, "declaration");
        this.levee = Objects.requireNonNull(levee, "levee");
    }

    public static Portage declarer(PortageId id, LocataireId locataire, Declaration declaration) {
        return new Portage(id, locataire, declaration, Optional.empty());
    }

    /** Lève le portage (règle 6) : une seule fois, à une date qui ne précède pas son début. */
    public void lever(LeveePortage nouvelle) {
        if (levee.isPresent()) {
            throw new PortageDejaLeve();
        }
        if (nouvelle.fin().isBefore(declaration.debut())) {
            throw ValidationEchouee.surLeChamp("fin", FIN_ANTERIEURE);
        }
        levee = Optional.of(nouvelle);
    }

    /** Actif ce jour : commencé, et pas encore terminé (la date de fin est incluse). */
    public boolean estActifLe(LocalDate jour) {
        return !jour.isBefore(declaration.debut()) && levee.map(fin -> !jour.isAfter(fin.fin())).orElse(true);
    }

    /** Dernier mouvement à signaler (ST-28) : la fin s'il est levé, sinon le début. */
    public PortageSignale signal(Instant le) {
        return levee.map(fin -> signal(PortageSignale.Mouvement.FIN, fin.fin(), le))
                .orElseGet(() -> signal(PortageSignale.Mouvement.DEBUT, declaration.debut(), le));
    }

    private PortageSignale signal(PortageSignale.Mouvement mouvement, LocalDate date, Instant le) {
        return new PortageSignale(locataire, id.valeur(), declaration.patient().valeur(), declaration.agent().valeur(), mouvement, date, le);
    }

    public PortageId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Declaration declaration() {
        return declaration;
    }

    public Optional<LeveePortage> levee() {
        return levee;
    }
}
