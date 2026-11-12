package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.surveillance.application.commande.PublierVersionCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.exception.DefinitionIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

/** Approuve et publie le brouillon (ST-03, règle 2, CA-1) : par une autre personne que son auteur. */
public class PublierVersionGestionnaire {

    private final DefinitionRepository definitions;
    private final Horloge horloge;

    public PublierVersionGestionnaire(DefinitionRepository definitions, Horloge horloge) {
        this.definitions = definitions;
        this.horloge = horloge;
    }

    @ModificationConfiguration(domaine = "surveillance.definition.publier", objet = "definition")
    public Version traiter(PublierVersionCommande commande) {
        Definition definition = definitions.charger(commande.locataire(), new DefinitionId(commande.definition()))
                .orElseThrow(DefinitionIntrouvable::new);
        Version publiee = definition.publier(commande.effetDu().orElseGet(horloge::aujourdhui), commande.approbateur());
        definitions.mettreAJour(definition);
        return publiee;
    }
}
