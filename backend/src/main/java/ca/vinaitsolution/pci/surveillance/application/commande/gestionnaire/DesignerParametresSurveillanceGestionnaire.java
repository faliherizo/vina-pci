package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerParametresSurveillanceCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

/** Le tenant désigne le catalogue de ses programmes de surveillance (ST-03, règle 5) : aucun nom n'est figé. */
public class DesignerParametresSurveillanceGestionnaire {

    static final String CATALOGUE_INCONNU = "surveillance.parametres.catalogue-inconnu";

    private final ParametresSurveillanceRepository parametres;
    private final ValeursCatalogue catalogues;

    public DesignerParametresSurveillanceGestionnaire(ParametresSurveillanceRepository parametres, ValeursCatalogue catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @ModificationConfiguration(domaine = "surveillance.parametres.designer")
    public void traiter(DesignerParametresSurveillanceCommande commande) {
        boolean estInconnu = commande.catalogueProgrammes()
                .filter(id -> catalogues.catalogue(commande.locataire(), id.toString()).isEmpty()).isPresent();
        if (estInconnu) {
            throw ValidationEchouee.surLeChamp("catalogueProgrammesId", CATALOGUE_INCONNU);
        }
        ParametresSurveillance courants = parametres.charger(commande.locataire());
        courants.designer(commande.catalogueProgrammes().map(CatalogueRef::new));
        parametres.enregistrer(courants);
    }
}
