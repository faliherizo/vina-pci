package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.referentiel.domaine.entite.ValeurCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CodeCatalogueDejaUtilise;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.ValeurCatalogueDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.CatalogueMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** La clé étrangère composite (tenant, catalogue) interdit de rattacher une valeur au catalogue d'un autre tenant. */
@Repository
public class ValeurCatalogueRepositoryAdaptateur implements ValeurCatalogueRepository {

    private final ValeurCatalogueDepot depot;
    private final PorteeLocataire portee;
    private final CatalogueMappeur mappeur;

    public ValeurCatalogueRepositoryAdaptateur(ValeurCatalogueDepot depot, PorteeLocataire portee, CatalogueMappeur mappeur) {
        this.depot = depot;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional
    public void ajouter(ValeurCatalogue valeur) {
        portee.appliquer(valeur.locataire());
        try {
            depot.saveAndFlush(mappeur.jpa(valeur));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, () -> new CodeCatalogueDejaUtilise(CodeCatalogueDejaUtilise.VALEUR));
        }
    }

    @Override
    @Transactional
    public void mettreAJour(ValeurCatalogue valeur) {
        portee.appliquer(valeur.locataire());
        depot.findById(new CatalogueJpa.Cle(valeur.locataire().valeur(), valeur.id().valeur()))
                .ifPresent(ligne -> ligne.modifier(mappeur.etat(valeur)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ValeurCatalogue> charger(LocataireId locataire, ValeurCatalogueId id) {
        portee.appliquer(locataire);
        return depot.findById(new CatalogueJpa.Cle(locataire.valeur(), id.valeur())).map(mappeur::valeur);
    }
}
