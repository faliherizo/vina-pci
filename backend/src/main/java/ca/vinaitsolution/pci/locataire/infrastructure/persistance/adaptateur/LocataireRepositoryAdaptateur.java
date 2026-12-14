package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.exception.CodeLocataireDejaUtilise;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MotifSuspension;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.LocataireMappeur;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Écritures de la console plateforme : portée plateforme (ADR 0011), unicité du code garantie par la base. */
@Repository
public class LocataireRepositoryAdaptateur implements LocataireRepository {

    private final LocataireDepot depot;
    private final PorteePlateforme portee;
    private final Horloge horloge;

    public LocataireRepositoryAdaptateur(LocataireDepot depot, PorteePlateforme portee, Horloge horloge) {
        this.depot = depot;
        this.portee = portee;
        this.horloge = horloge;
    }

    @Override
    @Transactional
    public void ajouter(Locataire locataire) {
        portee.appliquer();
        try {
            depot.saveAndFlush(LocataireMappeur.jpa(locataire, horloge.maintenant()));
        } catch (DataAccessException erreur) {
            throw ViolationUnicite.traduire(erreur, CodeLocataireDejaUtilise::new);
        }
    }

    @Override
    @Transactional
    public void mettreAJour(Locataire locataire) {
        portee.appliquer();
        depot.findById(locataire.id().valeur()).ifPresent(ligne ->
                ligne.suspendre(locataire.suspension().map(MotifSuspension::texte).orElse(null), horloge.maintenant()));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Locataire> charger(LocataireId id) {
        portee.appliquer();
        return depot.findById(id.valeur()).map(LocataireMappeur::locataire);
    }
}
