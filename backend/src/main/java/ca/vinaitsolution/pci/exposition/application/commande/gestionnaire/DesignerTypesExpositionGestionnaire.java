package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.exposition.application.commande.DesignerTypesExpositionCommande;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;

/** Le tenant désigne son catalogue des types d'exposition (ST-03 bis, règle 3) ; en changer efface les modes. */
public class DesignerTypesExpositionGestionnaire {

    static final String CATALOGUE_INCONNU = "exposition.parametres.catalogue-inconnu";

    private final ParametresExpositionRepository parametres;
    private final ValeursExpositionGestionnaire valeurs;

    public DesignerTypesExpositionGestionnaire(ParametresExpositionRepository parametres, ValeursExpositionGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "exposition.parametres.designer")
    public void traiter(DesignerTypesExpositionCommande commande) {
        if (commande.catalogue().filter(id -> !valeurs.existe(commande.locataire(), id)).isPresent()) {
            throw ValidationEchouee.surLeChamp("catalogueTypesId", CATALOGUE_INCONNU);
        }
        ParametresExposition courants = parametres.charger(commande.locataire());
        courants.designer(commande.catalogue().map(CatalogueRef::new));
        parametres.enregistrer(courants);
    }
}
