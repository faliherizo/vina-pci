package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PeriodeFinanciere;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** Calendrier financier en mémoire (ST-16 b) : copies défensives, comme une relecture en base. */
public final class ExerciceMemoire implements ExerciceFinancierRepository {

    private final Map<ExerciceId, ExerciceFinancier> exercices = new LinkedHashMap<>();

    @Override
    public void enregistrer(ExerciceFinancier exercice) {
        exercices.put(exercice.id(), copie(exercice));
    }

    @Override
    public Optional<ExerciceFinancier> charger(LocataireId locataire, ExerciceId exercice) {
        return Optional.ofNullable(exercices.get(exercice)).filter(trouve -> trouve.locataire().equals(locataire)).map(ExerciceMemoire::copie);
    }

    @Override
    public Optional<ExerciceFinancier> parNom(LocataireId locataire, NomExercice nom) {
        return du(locataire).filter(exercice -> exercice.nom().equals(nom)).findFirst().map(ExerciceMemoire::copie);
    }

    @Override
    public List<ExerciceFinancier> lister(LocataireId locataire) {
        return du(locataire).sorted(Comparator.comparing((ExerciceFinancier exercice) -> exercice.nom().valeur()).reversed())
                .limit(MAXIMUM).map(ExerciceMemoire::copie).toList();
    }

    private Stream<ExerciceFinancier> du(LocataireId locataire) {
        return exercices.values().stream().filter(exercice -> exercice.locataire().equals(locataire));
    }

    private static ExerciceFinancier copie(ExerciceFinancier exercice) {
        List<BornesPeriode> periodes = exercice.periodes().stream().map(PeriodeFinanciere::bornes).toList();
        return new ExerciceFinancier(exercice.id(), exercice.locataire(), exercice.nom(), periodes);
    }
}
