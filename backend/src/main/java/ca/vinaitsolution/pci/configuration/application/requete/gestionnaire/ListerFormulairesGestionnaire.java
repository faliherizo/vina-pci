package ca.vinaitsolution.pci.configuration.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.configuration.application.mappeur.FormulaireVueMappeur;
import ca.vinaitsolution.pci.configuration.application.requete.ListerFormulairesRequete;
import ca.vinaitsolution.pci.configuration.application.vue.FormulaireVue;
import ca.vinaitsolution.pci.configuration.domaine.port.FormulaireRepository;

import java.util.List;

/** Formulaires du tenant et leurs versions, par code (référentiel borné à 200). */
public class ListerFormulairesGestionnaire {

    private final FormulaireRepository formulaires;

    public ListerFormulairesGestionnaire(FormulaireRepository formulaires) {
        this.formulaires = formulaires;
    }

    @ReferentielBorne
    public List<FormulaireVue> traiter(ListerFormulairesRequete requete) {
        return formulaires.lister(requete.locataire()).stream().map(FormulaireVueMappeur::vue).toList();
    }
}
