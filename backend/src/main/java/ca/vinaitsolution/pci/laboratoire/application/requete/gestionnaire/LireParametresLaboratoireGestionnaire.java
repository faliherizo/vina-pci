package ca.vinaitsolution.pci.laboratoire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.laboratoire.application.requete.LireParametresLaboratoireRequete;
import ca.vinaitsolution.pci.laboratoire.application.vue.ParametresLaboratoireVue;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.ParametresLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

/** Paramètres du laboratoire et catalogues du tenant proposés au choix (référentiel borné, ≤ 200). */
public class LireParametresLaboratoireGestionnaire {

    private final ParametresLaboratoireRepository parametres;
    private final ValeursCatalogue catalogues;

    public LireParametresLaboratoireGestionnaire(ParametresLaboratoireRepository parametres, ValeursCatalogue catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @ReferentielBorne
    public ParametresLaboratoireVue traiter(LireParametresLaboratoireRequete requete) {
        ParametresLaboratoire.Designation designation = parametres.charger(requete.locataire()).designation();
        return new ParametresLaboratoireVue(designation.specimens().map(CatalogueRef::valeur),
                designation.organismes().map(CatalogueRef::valeur), designation.codes().codes(),
                catalogues.catalogues(requete.locataire()));
    }
}
