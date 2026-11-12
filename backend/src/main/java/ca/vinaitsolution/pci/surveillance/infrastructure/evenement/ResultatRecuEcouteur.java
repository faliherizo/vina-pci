package ca.vinaitsolution.pci.surveillance.infrastructure.evenement;

import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.laboratoire.domaine.evenement.ResultatRecu;
import ca.vinaitsolution.pci.surveillance.application.commande.EvaluerResultatCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.EvaluerResultatGestionnaire;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Évalue chaque résultat accepté, de façon synchrone dans l'unité de travail de sa réception (ADR de ST-03, EF-001) : une erreur
 * ici place le message en exception, la source le renvoie ; aucun résultat n'échappe à la surveillance.
 */
@Component
public class ResultatRecuEcouteur {

    private final EvaluerResultatGestionnaire evaluation;

    public ResultatRecuEcouteur(EvaluerResultatGestionnaire evaluation) {
        this.evaluation = evaluation;
    }

    @EventListener
    public void evaluer(ResultatRecu evenement) {
        evaluation.traiter(new EvaluerResultatCommande(evenement.locataire(), new ResultatHistoriqueVue(evenement.resultat(),
                evenement.patient(), evenement.sejour(), evenement.typeSpecimen(), evenement.organismes(), evenement.preleveLe())));
    }
}
