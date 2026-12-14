package ca.vinaitsolution.pci.organisation.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.organisation.domaine.entite.Installation;
import ca.vinaitsolution.pci.organisation.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.organisation.domaine.port.InstallationRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot.InstallationDepot;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.InstallationJpa;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur.OrganisationMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Unicité du code dans le tenant garantie par la base ; seule la fermeture se met à jour. */
@Repository
public class InstallationRepositoryAdaptateur implements InstallationRepository {

    private final InstallationDepot depot;
    private final PorteeLocataire portee;

    public InstallationRepositoryAdaptateur(InstallationDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Installation installation) {
        portee.appliquer(installation.locataire());
        try {
            depot.saveAndFlush(OrganisationMappeur.jpa(installation));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, () -> new CodeDejaUtilise(CodeDejaUtilise.INSTALLATION));
        }
    }

    @Override
    @Transactional
    public void mettreAJour(Installation installation) {
        portee.appliquer(installation.locataire());
        depot.findById(cle(installation.locataire(), installation.id()))
                .ifPresent(ligne -> ligne.fermer(installation.periode().activeAu().orElse(null)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Installation> charger(LocataireId locataire, InstallationId id) {
        portee.appliquer(locataire);
        return depot.findById(cle(locataire, id)).map(OrganisationMappeur::installation);
    }

    private static InstallationJpa.Cle cle(LocataireId locataire, InstallationId id) {
        return new InstallationJpa.Cle(locataire.valeur(), id.valeur());
    }
}
