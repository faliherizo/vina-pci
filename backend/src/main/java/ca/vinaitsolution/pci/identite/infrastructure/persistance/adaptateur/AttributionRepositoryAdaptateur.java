package ca.vinaitsolution.pci.identite.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.Attribution;
import ca.vinaitsolution.pci.identite.domaine.exception.AttributionDejaExistante;
import ca.vinaitsolution.pci.identite.domaine.port.AttributionRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.AttributionId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;
import ca.vinaitsolution.pci.identite.domaine.valeur.SujetUtilisateur;
import ca.vinaitsolution.pci.identite.infrastructure.persistance.depot.AttributionDepot;
import ca.vinaitsolution.pci.identite.infrastructure.persistance.mappeur.IdentitePersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** L'index unique (utilisateur, rôle, portée) tranche les attributions concurrentes en double. */
@Repository
public class AttributionRepositoryAdaptateur implements AttributionRepository {

    private final AttributionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public AttributionRepositoryAdaptateur(AttributionDepot depot, EntityManager entites,
                                           PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Attribution attribution) {
        portee.appliquer(attribution.locataire());
        try {
            entites.persist(IdentitePersistanceMappeur.enregistrement(attribution));
            entites.flush();
        } catch (RuntimeException erreur) {
            throw ViolationUnicite.traduire(erreur, AttributionDejaExistante::new);
        }
    }

    @Override
    @Transactional
    public void retirer(Attribution attribution) {
        portee.appliquer(attribution.locataire());
        depot.deleteById(attribution.id().valeur());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Attribution> charger(LocataireId locataire, AttributionId id) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), id.valeur()).map(IdentitePersistanceMappeur::attribution);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estAttribue(LocataireId locataire, RoleId role) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndRoleId(locataire.valeur(), role.valeur());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estDetenuPar(LocataireId locataire, RoleId role, SujetUtilisateur sujet) {
        portee.appliquer(locataire);
        return depot.estDetenuPar(locataire.valeur(), role.valeur(), sujet.valeur());
    }
}
