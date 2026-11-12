package ca.vinaitsolution.pci.alerte.domaine.entite;

import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteDejaAccusee;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Alerte porteur (ST-05, règles 2 et 4) : émise vers l'installation de destination d'un mouvement pour un portage actif ; elle
 * quitte la file une fois accusée, mais reste tracée (EF-018).
 */
public final class Alerte {

    private final AlerteId id;
    private final LocataireId locataire;
    private final Origine origine;
    private final MouvementRef mouvement;
    private final Instant emiseLe;
    private Optional<Signature> accuse;

    /** Portage déclencheur, son patient et son agent. */
    public record Origine(PortageId portage, PatientRef patient, ValeurRef agent) {

        public Origine {
            Objects.requireNonNull(portage, "portage");
            Objects.requireNonNull(patient, "patient");
            Objects.requireNonNull(agent, "agent");
        }
    }

    /** Identité de l'alerte : identifiant, tenant et moment d'émission. */
    public record Emission(AlerteId id, LocataireId locataire, Instant le) {

        public Emission {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(locataire, "locataire");
            Objects.requireNonNull(le, "le");
        }
    }

    public Alerte(Emission emission, Origine origine, MouvementRef mouvement, Optional<Signature> accuse) {
        Objects.requireNonNull(emission, "emission");
        this.id = emission.id();
        this.locataire = emission.locataire();
        this.emiseLe = emission.le();
        this.origine = Objects.requireNonNull(origine, "origine");
        this.mouvement = Objects.requireNonNull(mouvement, "mouvement");
        this.accuse = Objects.requireNonNull(accuse, "accuse");
    }

    public static Alerte emettre(Emission emission, Portage portage, MouvementRef mouvement) {
        return new Alerte(emission, new Origine(portage.id(), portage.declaration().patient(), portage.declaration().agent()),
                mouvement, Optional.empty());
    }

    /** Accusé de réception (CA-3) : une seule fois. */
    public void accuser(Signature signature) {
        if (accuse.isPresent()) {
            throw new AlerteDejaAccusee();
        }
        accuse = Optional.of(Objects.requireNonNull(signature, "signature"));
    }

    public AlerteId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Origine origine() {
        return origine;
    }

    public MouvementRef mouvement() {
        return mouvement;
    }

    public Instant emiseLe() {
        return emiseLe;
    }

    public Optional<Signature> accuse() {
        return accuse;
    }
}
