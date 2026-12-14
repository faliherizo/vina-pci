package ca.vinaitsolution.pci.organisation.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.organisation.domaine.entite.ParametresOrganisation;
import ca.vinaitsolution.pci.organisation.domaine.port.ParametresOrganisationRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.CatalogueTypesId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot.ParametresOrganisationDepot;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.ParametresOrganisationJpa;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Une ligne par tenant, créée à la première désignation, modifiée ensuite. */
@Repository
public class ParametresOrganisationRepositoryAdaptateur implements ParametresOrganisationRepository {

    private final ParametresOrganisationDepot depot;
    private final PorteeLocataire portee;
    private final Horloge horloge;

    public ParametresOrganisationRepositoryAdaptateur(ParametresOrganisationDepot depot, PorteeLocataire portee, Horloge horloge) {
        this.depot = depot;
        this.portee = portee;
        this.horloge = horloge;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresOrganisation charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur())
                .map(ligne -> new ParametresOrganisation(locataire, catalogue(ligne.catalogueTypes()),
                        catalogue(ligne.catalogueClienteles())))
                .orElseGet(() -> ParametresOrganisation.initiaux(locataire));
    }

    @Override
    @Transactional
    public void enregistrer(ParametresOrganisation parametres) {
        portee.appliquer(parametres.locataire());
        ParametresOrganisationJpa ligne = depot.findById(parametres.locataire().valeur())
                .orElseGet(() -> new ParametresOrganisationJpa(parametres.locataire().valeur()));
        ligne.designer(parametres.catalogueTypes().map(CatalogueTypesId::valeur).orElse(null),
                parametres.catalogueClienteles().map(CatalogueTypesId::valeur).orElse(null), horloge.maintenant());
        depot.save(ligne);
    }

    private static Optional<CatalogueTypesId> catalogue(UUID valeur) {
        return Optional.ofNullable(valeur).map(CatalogueTypesId::new);
    }
}
