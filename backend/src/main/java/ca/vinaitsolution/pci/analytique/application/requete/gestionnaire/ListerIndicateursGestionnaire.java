package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.analytique.application.mappeur.IndicateurVueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.ListerIndicateursRequete;
import ca.vinaitsolution.pci.analytique.application.vue.IndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;

import java.util.List;

/** Indicateurs du tenant par code (référentiel borné à 200). */
public class ListerIndicateursGestionnaire {

    private final IndicateurRepository indicateurs;

    public ListerIndicateursGestionnaire(IndicateurRepository indicateurs) {
        this.indicateurs = indicateurs;
    }

    @ReferentielBorne
    public List<IndicateurVue> traiter(ListerIndicateursRequete requete) {
        return indicateurs.lister(requete.locataire()).stream().map(IndicateurVueMappeur::vue).toList();
    }
}
