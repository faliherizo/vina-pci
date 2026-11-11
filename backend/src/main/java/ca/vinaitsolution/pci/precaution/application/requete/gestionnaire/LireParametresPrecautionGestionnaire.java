package ca.vinaitsolution.pci.precaution.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ValeursPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.LireParametresPrecautionRequete;
import ca.vinaitsolution.pci.precaution.application.vue.ParametresPrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.RolePrecaution;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

/** Désignations, catalogues à désigner et valeurs des catalogues désignés (référentiels bornés, ≤ 200 chacun). */
public class LireParametresPrecautionGestionnaire {

    private final ParametresPrecautionRepository parametres;
    private final ValeursCatalogue catalogues;
    private final ValeursPrecautionGestionnaire valeurs;

    public LireParametresPrecautionGestionnaire(ParametresPrecautionRepository parametres, ValeursCatalogue catalogues,
                                                ValeursPrecautionGestionnaire valeurs) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.valeurs = valeurs;
    }

    @ReferentielBorne
    public ParametresPrecautionVue traiter(LireParametresPrecautionRequete requete) {
        LocataireId locataire = requete.locataire();
        ParametresPrecaution.Designation designation = parametres.charger(locataire).designation();
        return new ParametresPrecautionVue(new ParametresPrecautionVue.Designations(
                designation.types().map(CatalogueRef::valeur), designation.motifs().map(CatalogueRef::valeur),
                designation.motifsLevee().map(CatalogueRef::valeur)), catalogues.catalogues(locataire),
                new ParametresPrecautionVue.Valeurs(valeurs.valeurs(locataire, RolePrecaution.TYPE),
                        valeurs.valeurs(locataire, RolePrecaution.MOTIF), valeurs.valeurs(locataire, RolePrecaution.MOTIF_LEVEE)));
    }
}
