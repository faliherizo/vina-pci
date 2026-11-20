package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.mappeur.ExerciceVueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.ListerExercicesRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ExerciceVue;
import ca.vinaitsolution.pci.analytique.domaine.port.ExerciceFinancierRepository;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;

import java.util.List;

/** Calendrier financier du tenant (ST-16 b) : exercices du plus récent au plus ancien, bornés par le dépôt. */
public class ListerExercicesGestionnaire {

    private final ExerciceFinancierRepository exercices;

    public ListerExercicesGestionnaire(ExerciceFinancierRepository exercices) {
        this.exercices = exercices;
    }

    /** Bornée par le dépôt : au plus 100 exercices. */
    @ReferentielBorne
    public List<ExerciceVue> traiter(ListerExercicesRequete requete) {
        return exercices.lister(requete.locataire()).stream().map(ExerciceVueMappeur::vue).toList();
    }
}
