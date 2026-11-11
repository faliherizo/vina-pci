package ca.vinaitsolution.pci.precaution.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionDejaLevee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Declaration;
import ca.vinaitsolution.pci.precaution.domaine.valeur.Levee;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;

import java.util.Objects;
import java.util.Optional;

/** Précaution additionnelle d'un patient dans une installation (ST-04, règles 2 et 3) : déclarée, puis levée une seule fois. */
public final class Precaution {

    public static final String PERIODE_INVALIDE = "precaution.periode-invalide";

    private final PrecautionId id;
    private final LocataireId locataire;
    private final Declaration declaration;
    private Optional<Levee> levee;

    public Precaution(PrecautionId id, LocataireId locataire, Declaration declaration, Optional<Levee> levee) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.declaration = Objects.requireNonNull(declaration, "declaration");
        this.levee = Objects.requireNonNull(levee, "levee");
        this.levee.ifPresent(this::exigerFinApresDebut);
    }

    public static Precaution declarer(PrecautionId id, LocataireId locataire, Declaration declaration) {
        return new Precaution(id, locataire, declaration, Optional.empty());
    }

    public void lever(Levee nouvelle) {
        if (levee.isPresent()) {
            throw new PrecautionDejaLevee();
        }
        exigerFinApresDebut(nouvelle);
        levee = Optional.of(nouvelle);
    }

    private void exigerFinApresDebut(Levee candidate) {
        if (candidate.fin().isBefore(declaration.debut())) {
            throw ValidationEchouee.surLeChamp("fin", PERIODE_INVALIDE);
        }
    }

    public boolean estActive() {
        return levee.isEmpty();
    }

    public PrecautionId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Declaration declaration() {
        return declaration;
    }

    public Optional<Levee> levee() {
        return levee;
    }
}
