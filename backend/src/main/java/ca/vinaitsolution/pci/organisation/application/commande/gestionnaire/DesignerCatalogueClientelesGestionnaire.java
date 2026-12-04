package ca.vinaitsolution.pci.organisation.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.organisation.application.commande.DesignerCatalogueClientelesCommande;
import ca.vinaitsolution.pci.organisation.application.port.CataloguesReferentiel;
import ca.vinaitsolution.pci.organisation.domaine.entite.ParametresOrganisation;
import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CatalogueTypesId;

/** Le tenant désigne lequel de ses catalogues fournit les clientèles des unités (ST-36 b, ADR 0005) : aucun nom n'est figé. */
public class DesignerCatalogueClientelesGestionnaire {

    private final ParametresOrganisationRepository parametres;
    private final CataloguesReferentiel catalogues;

    public DesignerCatalogueClientelesGestionnaire(ParametresOrganisationRepository parametres, CataloguesReferentiel catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @ModificationConfiguration(domaine = "organisation.parametres.clienteles")
    public void traiter(DesignerCatalogueClientelesCommande commande) {
        boolean estInconnu = commande.catalogue()
                .filter(id -> catalogues.catalogue(commande.locataire(), new CatalogueTypesId(id)).isEmpty()).isPresent();
        if (estInconnu) {
            throw ValidationEchouee.surLeChamp("catalogueClientelesId", DesignerCatalogueTypesGestionnaire.CATALOGUE_INCONNU);
        }
        ParametresOrganisation courants = parametres.charger(commande.locataire());
        courants.designerCatalogueClienteles(commande.catalogue().map(CatalogueTypesId::new));
        parametres.enregistrer(courants);
    }
}
