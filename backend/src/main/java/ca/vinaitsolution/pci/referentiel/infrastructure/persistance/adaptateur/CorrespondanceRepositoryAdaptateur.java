package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CollisionCorrespondance;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CorrespondanceRemplacee;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.CorrespondanceDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.CatalogueMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * L'index unique partiel ou filtré (correspondances non fermées) tranche les créations concurrentes ; la fermeture conditionnelle
 * ({@code effetAu IS NULL}) tranche les remplacements concurrents.
 */
@Repository
public class CorrespondanceRepositoryAdaptateur implements CorrespondanceRepository {

    private final CorrespondanceDepot depot;
    private final PorteeLocataire portee;

    public CorrespondanceRepositoryAdaptateur(CorrespondanceDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Correspondance correspondance) {
        portee.appliquer(correspondance.locataire());
        inserer(correspondance);
    }

    @Override
    @Transactional
    public void remplacer(Correspondance fermee, Correspondance remplacante) {
        portee.appliquer(fermee.locataire());
        int fermees = depot.fermer(fermee.locataire().valeur(), fermee.id().valeur(), fermee.periode().effetAu().orElseThrow());
        if (fermees == 0) {
            throw new CorrespondanceRemplacee();
        }
        inserer(remplacante);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Correspondance> charger(LocataireId locataire, CorrespondanceId id) {
        portee.appliquer(locataire);
        return depot.findById(new CatalogueJpa.Cle(locataire.valeur(), id.valeur())).map(CatalogueMappeur::correspondance);
    }

    private void inserer(Correspondance correspondance) {
        try {
            depot.saveAndFlush(CatalogueMappeur.jpa(correspondance));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, CollisionCorrespondance::new);
        }
    }
}
