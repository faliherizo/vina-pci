package ca.vinaitsolution.pci.analytique.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ValeursAnalytiqueGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.LireParametresAnalytiqueRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ParametresAnalytiqueVue;

/** Valeurs proposées aux formules : programmes, états, types d'exposition (référentiels bornés). */
public class LireParametresAnalytiqueGestionnaire {

    private final ValeursAnalytiqueGestionnaire valeurs;

    public LireParametresAnalytiqueGestionnaire(ValeursAnalytiqueGestionnaire valeurs) {
        this.valeurs = valeurs;
    }

    @ReferentielBorne
    public ParametresAnalytiqueVue traiter(LireParametresAnalytiqueRequete requete) {
        LocataireId locataire = requete.locataire();
        return new ParametresAnalytiqueVue(valeurs.programmes(locataire), valeurs.etats(locataire), valeurs.typesExposition(locataire));
    }
}
