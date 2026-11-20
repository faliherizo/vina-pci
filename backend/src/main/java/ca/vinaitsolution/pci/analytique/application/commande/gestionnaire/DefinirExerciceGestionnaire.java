package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.commande.DefinirExerciceCommande;
import ca.vinaitsolution.pci.analytique.domaine.entite.ExerciceFinancier;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.BornesPeriode;
import ca.vinaitsolution.pci.analytique.domaine.valeur.ExerciceId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.NomExercice;
import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Enregistre un exercice financier (ST-16 b, règle 11, CA-7 et CA-8) : un exercice du même nom voit ses périodes remplacées, sinon il
 * est créé. Modification journalisée comme configuration (ADR 0013).
 */
public class DefinirExerciceGestionnaire {

    static final String DEBUT_REQUIS = "analytique.exercice.debut-requis";
    static final String FIN_REQUISE = "analytique.exercice.fin-requise";

    private final ExerciceFinancierRepository exercices;
    private final GenerateurIdentifiant generateur;

    public DefinirExerciceGestionnaire(ExerciceFinancierRepository exercices, GenerateurIdentifiant generateur) {
        this.exercices = exercices;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "analytique.calendrier.definir")
    public ExerciceId traiter(DefinirExerciceCommande commande) {
        NomExercice nom = new NomExercice(commande.nom().orElse(""));
        List<BornesPeriode> periodes = bornes(commande.periodes());
        Optional<ExerciceFinancier> existant = exercices.parNom(commande.locataire(), nom);
        existant.ifPresent(exercice -> exercice.redefinir(periodes));
        ExerciceFinancier exercice = existant.orElseGet(() -> new ExerciceFinancier(new ExerciceId(generateur.nouveau()),
                commande.locataire(), nom, periodes));
        exercices.enregistrer(exercice);
        return exercice.id();
    }

    private static List<BornesPeriode> bornes(List<DefinirExerciceCommande.PeriodeSaisie> saisies) {
        List<BornesPeriode> bornes = new ArrayList<>();
        for (int rang = 0; rang < saisies.size(); rang++) {
            DefinirExerciceCommande.PeriodeSaisie saisie = saisies.get(rang);
            String champ = "periodes[" + rang + "]";
            bornes.add(new BornesPeriode(saisie.debut().orElseThrow(() -> ValidationEchouee.surLeChamp(champ + ".debut", DEBUT_REQUIS)),
                    saisie.fin().orElseThrow(() -> ValidationEchouee.surLeChamp(champ + ".fin", FIN_REQUISE))));
        }
        return bornes;
    }
}
