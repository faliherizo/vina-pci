package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.port.ModulesLocataireLecture;
import ca.vinaitsolution.pci.locataire.domaine.entite.ModulesLocataire;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.domaine.valeur.OffreId;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.LocataireJpa;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.ListeModulesMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Accès fonctionnel dans le registre des tenants (colonnes {@code modules_inactifs} et {@code offre_id}), en portée plateforme
 * (ADR 0011, ADR 0019, ADR 0020).
 */
@Repository
public class ModulesLocataireRepositoryAdaptateur implements ModulesLocataireRepository, ModulesLocataireLecture {

    private final LocataireDepot depot;
    private final PorteePlateforme portee;
    private final Horloge horloge;

    public ModulesLocataireRepositoryAdaptateur(LocataireDepot depot, PorteePlateforme portee, Horloge horloge) {
        this.depot = depot;
        this.portee = portee;
        this.horloge = horloge;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ModulesLocataire> charger(LocataireId locataire) {
        portee.appliquer();
        return depot.findById(locataire.valeur()).map(ligne -> acces(locataire, ligne));
    }

    private static ModulesLocataire acces(LocataireId locataire, LocataireJpa ligne) {
        Set<CodeModule> inactifs = ListeModulesMappeur.codes(ligne.modulesInactifs()).stream().map(CodeModule::new)
                .collect(Collectors.toSet());
        return new ModulesLocataire(locataire, inactifs, Optional.ofNullable(ligne.offreId()).map(OffreId::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Set<String>> inactifs(LocataireId locataire) {
        portee.appliquer();
        return depot.findById(locataire.valeur()).map(ligne -> ListeModulesMappeur.codes(ligne.modulesInactifs()));
    }

    @Override
    @Transactional
    public void enregistrer(ModulesLocataire modules) {
        portee.appliquer();
        depot.findById(modules.locataire().valeur()).ifPresent(ligne -> ligne.regler(
                ListeModulesMappeur.tableau(modules.inactifs().stream().map(CodeModule::valeur).toList()),
                modules.offre().map(OffreId::valeur).orElse(null), horloge.maintenant()));
    }
}
