package ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.validator.ErreursValidation;
import ca.vinaitsolution.pci.referentiel.application.commande.CreerCatalogueCommande;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Libelles;

import java.util.Optional;

/** Crée un catalogue (MT-04, CA-1) ; l'unicité du code dans le tenant est garantie par la base. */
public class CreerCatalogueGestionnaire {

    private final CatalogueRepository catalogues;
    private final GenerateurIdentifiant generateur;

    public CreerCatalogueGestionnaire(CatalogueRepository catalogues, GenerateurIdentifiant generateur) {
        this.catalogues = catalogues;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "referentiel.catalogue.creer")
    public CatalogueId traiter(CreerCatalogueCommande commande) {
        ErreursValidation erreurs = new ErreursValidation();
        Optional<CodeCatalogue> code = erreurs.champ(() -> new CodeCatalogue(commande.code()));
        Optional<Libelles> libelles = erreurs.champ(() -> new Libelles(commande.libelles()));
        erreurs.verifier();
        Catalogue catalogue = new Catalogue(new CatalogueId(generateur.nouveau()), commande.locataire(),
                code.orElseThrow(), libelles.orElseThrow());
        catalogues.ajouter(catalogue);
        return catalogue.id();
    }
}
