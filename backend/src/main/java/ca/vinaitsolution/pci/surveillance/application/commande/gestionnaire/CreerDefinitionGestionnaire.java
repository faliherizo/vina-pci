package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.application.commande.CreerDefinitionCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.util.List;
import java.util.UUID;

/** Crée une définition (ST-03, règle 5) : programme en vigueur du catalogue que le tenant a désigné. */
public class CreerDefinitionGestionnaire {

    static final String PROGRAMME_INCONNU = "surveillance.definition.programme-inconnu";

    private final DefinitionRepository definitions;
    private final ParametresSurveillanceRepository parametres;
    private final ValeursCatalogue catalogues;
    private final GenerateurIdentifiant generateur;

    public CreerDefinitionGestionnaire(DefinitionRepository definitions, ParametresSurveillanceRepository parametres,
                                       ValeursCatalogue catalogues, GenerateurIdentifiant generateur) {
        this.definitions = definitions;
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "surveillance.definition.creer")
    public DefinitionId traiter(CreerDefinitionCommande commande) {
        UUID programme = commande.programme().filter(id -> parametres.charger(commande.locataire()).programmes()
                        .map(catalogue -> catalogues.valeurs(commande.locataire(), catalogue.valeur().toString()))
                        .orElseGet(List::of).stream()
                        .anyMatch(valeur -> valeur.id().equals(id) && valeur.estEnVigueur()))
                .orElseThrow(() -> ValidationEchouee.surLeChamp("programmeId", PROGRAMME_INCONNU));
        Definition definition = Definition.creer(new DefinitionId(generateur.nouveau()), commande.locataire(),
                new Definition.Identite(new CodeDefinition(commande.code()), new Libelles(commande.libelles()),
                        new ValeurRef(programme)));
        definitions.ajouter(definition);
        return definition.id();
    }
}
