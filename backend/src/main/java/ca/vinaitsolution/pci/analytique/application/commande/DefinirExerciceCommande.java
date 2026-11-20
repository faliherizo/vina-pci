package ca.vinaitsolution.pci.analytique.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Enregistre un exercice financier (ST-16 b, règle 11) : création, ou remplacement des périodes d'un exercice du même nom. */
public record DefinirExerciceCommande(LocataireId locataire, Optional<String> nom, List<PeriodeSaisie> periodes) {

    public DefinirExerciceCommande {
        periodes = List.copyOf(periodes);
    }

    /** Bornes saisies, incluses ; absentes : refusées par champ. */
    public record PeriodeSaisie(Optional<LocalDate> debut, Optional<LocalDate> fin) {
    }
}
