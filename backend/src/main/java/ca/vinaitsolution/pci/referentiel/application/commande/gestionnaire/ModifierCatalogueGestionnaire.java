package ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.referentiel.application.commande.ModifierCatalogueCommande;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CatalogueIntrouvable;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Libelles;

/** Modifie les libellés d'un catalogue sans toucher à son code (MT-04 bis, règle 1). */
public class ModifierCatalogueGestionnaire {

    private final CatalogueRepository catalogues;

    public ModifierCatalogueGestionnaire(CatalogueRepository catalogues) {
        this.catalogues = catalogues;
    }

    @ModificationConfiguration(domaine = "referentiel.catalogue.modifier", objet = "catalogue")
    public void traiter(ModifierCatalogueCommande commande) {
        Libelles libelles = new Libelles(commande.libelles());
        Catalogue catalogue = catalogues.charger(commande.locataire(), commande.catalogue())
                .orElseThrow(CatalogueIntrouvable::new);
        catalogues.mettreAJour(catalogue.renommer(libelles));
    }
}
