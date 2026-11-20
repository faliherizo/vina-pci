package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.analytique.application.mappeur.ExerciceVueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.GenererPeriodesRequete;
import ca.vinaitsolution.pci.analytique.application.vue.PeriodeFinanciereVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.StrategieGenerationPeriodes;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;

import java.time.LocalDate;
import java.util.List;

/** Propose les périodes d'un exercice (ST-16 b, règle 11) sans rien enregistrer : la proposition se corrige avant l'enregistrement. */
public class GenererPeriodesGestionnaire {

    static final String STRATEGIE_INCONNUE = "analytique.exercice.strategie-inconnue";
    static final String DEBUT_REQUIS = "analytique.exercice.debut-requis";

    /** Bornée par la stratégie : au plus 13 périodes. */
    @ReferentielBorne
    public List<PeriodeFinanciereVue> traiter(GenererPeriodesRequete requete) {
        StrategieGenerationPeriodes strategie = requete.strategie().flatMap(StrategieGenerationPeriodes::parNom)
                .orElseThrow(() -> ValidationEchouee.surLeChamp("strategie", STRATEGIE_INCONNUE));
        LocalDate debut = requete.debut().orElseThrow(() -> ValidationEchouee.surLeChamp("debut", DEBUT_REQUIS));
        return ExerciceVueMappeur.periodes(strategie.generer(debut));
    }
}
