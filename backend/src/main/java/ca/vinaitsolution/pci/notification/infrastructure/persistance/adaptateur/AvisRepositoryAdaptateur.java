package ca.vinaitsolution.pci.notification.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.notification.domaine.entite.Avis;
import ca.vinaitsolution.pci.notification.domaine.port.AvisRepository;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.depot.AvisDepot;
import ca.vinaitsolution.pci.notification.infrastructure.persistance.jpa.AvisJpa;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Avis du tenant (ST-32), toujours dans la portée du tenant (RLS). */
@Repository
public class AvisRepositoryAdaptateur implements AvisRepository {

    private final AvisDepot depot;
    private final PorteeLocataire portee;

    public AvisRepositoryAdaptateur(AvisDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Avis avis) {
        portee.appliquer(avis.locataire());
        depot.save(new AvisJpa(new AvisJpa.Cle(avis.locataire().valeur(), avis.id().valeur()), avis.type().name(), avis.emisLe()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Avis> trouver(LocataireId locataire, AvisId id) {
        portee.appliquer(locataire);
        return depot.findById(new AvisJpa.Cle(locataire.valeur(), id.valeur()))
                .flatMap(ligne -> TypeNotification.parNom(ligne.type()).map(type -> new Avis(locataire, id, type, ligne.emisLe())));
    }
}
