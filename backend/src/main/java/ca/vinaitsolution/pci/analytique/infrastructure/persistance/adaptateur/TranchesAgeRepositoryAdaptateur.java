package ca.vinaitsolution.pci.analytique.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.analytique.domaine.port.TranchesAgeRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.depot.ParametreVentilationDepot;
import ca.vinaitsolution.pci.analytique.infrastructure.persistance.jpa.ParametreVentilationJpa;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Tranches d'âge du tenant (Spring Data JPA, ADR 0009 ; ST-36 b) : création ou remplacement des bornes. */
@Repository
public class TranchesAgeRepositoryAdaptateur implements TranchesAgeRepository {

    private final ParametreVentilationDepot depot;
    private final PorteeLocataire portee;

    public TranchesAgeRepositoryAdaptateur(ParametreVentilationDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TranchesAge> charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(parametre -> new TranchesAge(parametre.bornes()));
    }

    @Override
    @Transactional
    public void enregistrer(LocataireId locataire, TranchesAge tranches) {
        portee.appliquer(locataire);
        depot.findById(locataire.valeur()).ifPresentOrElse(existant -> existant.redefinir(tranches.bornes()),
                () -> depot.save(new ParametreVentilationJpa(locataire.valeur(), tranches.bornes())));
    }
}
