package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CodeCatalogueDejaUtilise;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.CatalogueDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.CatalogueMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Unicité du code dans le tenant garantie par la base ; seuls les libellés se modifient. */
@Repository
public class CatalogueRepositoryAdaptateur implements CatalogueRepository {

    private final CatalogueDepot depot;
    private final PorteeLocataire portee;
    private final CatalogueMappeur mappeur;

    public CatalogueRepositoryAdaptateur(CatalogueDepot depot, PorteeLocataire portee, CatalogueMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional
    public void ajouter(Catalogue catalogue) {
        portee.appliquer(catalogue.locataire());
        try {
            depot.saveAndFlush(mappeur.jpa(catalogue));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, () -> new CodeCatalogueDejaUtilise(CodeCatalogueDejaUtilise.CATALOGUE));
        }
    }

    @Override
    @Transactional
    public void mettreAJour(Catalogue catalogue) {
        portee.appliquer(catalogue.locataire());
        depot.findById(cle(catalogue.locataire(), catalogue.id()))
                .ifPresent(ligne -> ligne.renommer(mappeur.libelles(catalogue.libelles())));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Catalogue> charger(LocataireId locataire, CatalogueId id) {
        portee.appliquer(locataire);
        return depot.findById(cle(locataire, id)).map(mappeur::catalogue);
    }

    private static CatalogueJpa.Cle cle(LocataireId locataire, CatalogueId id) {
        return new CatalogueJpa.Cle(locataire.valeur(), id.valeur());
    }
}
