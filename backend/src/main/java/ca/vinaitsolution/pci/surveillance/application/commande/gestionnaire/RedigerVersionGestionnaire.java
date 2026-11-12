package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.surveillance.application.commande.RedigerVersionCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;

/** Rédige le brouillon d'une définition (ST-03, règles 6 et 7). */
public class RedigerVersionGestionnaire {

    private final DefinitionRepository definitions;
    private final FabriqueCriteresGestionnaire fabrique;

    public RedigerVersionGestionnaire(DefinitionRepository definitions, FabriqueCriteresGestionnaire fabrique) {
        this.definitions = definitions;
        this.fabrique = fabrique;
    }

    @ModificationConfiguration(domaine = "surveillance.definition.rediger", objet = "definition")
    public int traiter(RedigerVersionCommande commande) {
        Definition definition = definitions.charger(commande.locataire(), new DefinitionId(commande.definition()))
                .orElseThrow(DefinitionIntrouvable::new);
        definition.rediger(fabrique.criteres(commande.locataire(), commande.criteres()), commande.auteur());
        definitions.mettreAJour(definition);
        return definition.brouillon().orElseThrow().numero();
    }
}
