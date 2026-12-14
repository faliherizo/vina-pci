package ca.vinaitsolution.pci.locataire.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.ModulesInactifs;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.ListeModulesMappeur;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Modules désactivés du tenant, lus à chaque requête dans la portée du tenant lui-même (la RLS ne lui montre que sa ligne), comme
 * son statut actif (ADR 0019). Tenant inconnu : aucun module désactivé (son jeton est déjà refusé par le contrôle du tenant actif).
 */
@Component
public class ModulesInactifsAdaptateur implements ModulesInactifs {

    private final LocataireDepot depot;
    private final PorteeLocataire portee;

    public ModulesInactifsAdaptateur(LocataireDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> modulesInactifs(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.modulesInactifs(locataire.valeur()).map(ligne -> ListeModulesMappeur.codes(ligne.codes()))
                .orElse(Set.of());
    }
}
