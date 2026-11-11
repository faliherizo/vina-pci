package ca.vinaitsolution.pci.parcours.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.exception.ChronologieInvalide;
import ca.vinaitsolution.pci.parcours.domaine.exception.SejourClos;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Séjour d'un patient dans une installation (ST-01, ST-04). Invariants : il commence par une admission ; la chronologie ne
 * recule jamais ; clos par la sortie, il ne reçoit plus rien.
 */
public final class Sejour {

    private final SejourId id;
    private final LocataireId locataire;
    private final ContexteSejour contexte;
    private final List<Mouvement> mouvements;
    private Optional<LocalDateTime> sortie;

    /** Historique d'un séjour existant : mouvements dans l'ordre et sortie éventuelle. */
    public record Historique(List<Mouvement> mouvements, Optional<LocalDateTime> sortie) {

        public Historique {
            mouvements = List.copyOf(mouvements);
            Objects.requireNonNull(sortie, "sortie");
            if (mouvements.isEmpty() || mouvements.getFirst().nature() != NatureMouvement.ADMISSION) {
                throw new IllegalArgumentException("Un séjour commence par une admission");
            }
        }
    }

    public Sejour(SejourId id, LocataireId locataire, ContexteSejour contexte, Historique historique) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.contexte = Objects.requireNonNull(contexte, "contexte");
        this.mouvements = new ArrayList<>(historique.mouvements());
        this.sortie = historique.sortie();
    }

    public static Sejour admettre(SejourId id, LocataireId locataire, ContexteSejour contexte, Mouvement admission) {
        return new Sejour(id, locataire, contexte, new Historique(
                List.of(new Mouvement(admission.unite(), admission.debut(), NatureMouvement.ADMISSION)), Optional.empty()));
    }

    public void transferer(UniteRef unite, LocalDateTime debut) {
        exigerOuvertEtPosterieur(debut);
        mouvements.add(new Mouvement(unite, debut, NatureMouvement.TRANSFERT));
    }

    public void sortir(LocalDateTime moment) {
        exigerOuvertEtPosterieur(moment);
        sortie = Optional.of(moment);
    }

    private void exigerOuvertEtPosterieur(LocalDateTime moment) {
        if (sortie.isPresent()) {
            throw new SejourClos();
        }
        if (moment.isBefore(mouvements.getLast().debut())) {
            throw new ChronologieInvalide();
        }
    }

    public SejourId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public ContexteSejour contexte() {
        return contexte;
    }

    public Historique historique() {
        return new Historique(mouvements, sortie);
    }
}
