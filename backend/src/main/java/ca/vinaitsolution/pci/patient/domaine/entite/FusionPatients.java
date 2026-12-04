package ca.vinaitsolution.pci.patient.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionDejaDefaite;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionImpossible;
import ca.vinaitsolution.pci.patient.domaine.valeur.FusionId;
import ca.vinaitsolution.pci.patient.domaine.valeur.MotifDefusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Fusion de deux dossiers (ST-38, ADR 0041) : le dossier absorbé est rattaché au survivant sans qu'aucune donnée ne soit déplacée ;
 * la fusion reste tracée (origine, moment) et se défait une seule fois, avec un motif.
 */
public class FusionPatients {

    private final LocataireId locataire;
    private final FusionId id;
    private final Parties parties;
    private final Application application;
    private Defusion defusion;

    /** Dossiers en cause : le survivant garde l'identité, l'absorbé lui est rattaché. */
    public record Parties(PatientId survivant, PatientId absorbe) {

        public Parties {
            Objects.requireNonNull(survivant, "survivant");
            Objects.requireNonNull(absorbe, "absorbe");
            if (survivant.equals(absorbe)) {
                throw new FusionImpossible();
            }
        }
    }

    /** Application de la fusion : provenance et moment. */
    public record Application(OrigineFusion origine, Instant le) {

        public Application {
            Objects.requireNonNull(origine, "origine");
            Objects.requireNonNull(le, "le");
        }
    }

    /** Défusion par le pilote : qui, quand, pourquoi. */
    public record Defusion(Acteur par, Instant le, MotifDefusion motif) {

        public Defusion {
            Objects.requireNonNull(par, "par");
            Objects.requireNonNull(le, "le");
            Objects.requireNonNull(motif, "motif");
        }
    }

    /** Reconstitue une fusion, défaite ou non ({@code defusion} vide). */
    public FusionPatients(LocataireId locataire, FusionId id, Parties parties, Historique historique) {
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.id = Objects.requireNonNull(id, "id");
        this.parties = Objects.requireNonNull(parties, "parties");
        this.application = historique.application();
        this.defusion = historique.defusion().orElse(null);
    }

    /** Historique d'une fusion : application, puis défusion éventuelle. */
    public record Historique(Application application, Optional<Defusion> defusion) {

        public Historique {
            Objects.requireNonNull(application, "application");
            Objects.requireNonNull(defusion, "defusion");
        }
    }

    public static FusionPatients appliquer(LocataireId locataire, FusionId id, Parties parties, Application application) {
        return new FusionPatients(locataire, id, parties, new Historique(application, Optional.empty()));
    }

    public void defaire(Defusion defusion) {
        if (!estActive()) {
            throw new FusionDejaDefaite();
        }
        this.defusion = Objects.requireNonNull(defusion, "defusion");
    }

    public boolean estActive() {
        return defusion == null;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public FusionId id() {
        return id;
    }

    public Parties parties() {
        return parties;
    }

    public Historique historique() {
        return new Historique(application, Optional.ofNullable(defusion));
    }
}
