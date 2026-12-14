package ca.vinaitsolution.pci.organisation.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.UniteId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot.UniteDepot;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur.OrganisationMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** La clé étrangère composite (tenant, installation) interdit de rattacher une unité à l'installation d'un autre tenant. */
@Repository
public class UniteRepositoryAdaptateur implements UniteRepository {

    private final UniteDepot depot;
    private final PorteeLocataire portee;

    public UniteRepositoryAdaptateur(UniteDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Unite unite) {
        portee.appliquer(unite.locataire());
        try {
            depot.saveAndFlush(OrganisationMappeur.jpa(unite));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, () -> new CodeDejaUtilise(CodeDejaUtilise.UNITE));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Unite> charger(LocataireId locataire, InstallationId installation, UniteId unite) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndInstallationIdAndId(locataire.valeur(), installation.valeur(), unite.valeur())
                .map(ligne -> OrganisationMappeur.unite(locataire, ligne));
    }

    @Override
    @Transactional
    public void mettreAJour(Unite unite) {
        portee.appliquer(unite.locataire());
        depot.findByLocataireIdAndInstallationIdAndId(unite.locataire().valeur(), unite.installation().valeur(), unite.id().valeur())
                .ifPresent(ligne -> ligne.attribuerClientele(unite.clientele().map(ClienteleId::valeur).orElse(null)));
    }
}
