package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.surveillance.application.commande.CreerDefinitionCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.ImporterJeuReferenceCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.RedigerVersionCommande;
import ca.vinaitsolution.pci.surveillance.domaine.exception.JeuReferenceAbsent;

import java.util.UUID;

/**
 * Importe le jeu de référence (ST-31, R-4) : chaque définition nouvelle est créée, chaque définition nouvelle ou modifiée reçoit
 * un brouillon dont l'auteur est l'éditeur. Le pilote l'approuve par la publication (auteur ≠ approbateur). Les mêmes validations
 * et la même consignation que la saisie s'appliquent ; un second import ne trouve plus rien à importer.
 */
public class ImporterJeuReferenceGestionnaire {

    private final ComparaisonJeuReferenceGestionnaire comparaison;
    private final CreerDefinitionGestionnaire creation;
    private final RedigerVersionGestionnaire redaction;

    public ImporterJeuReferenceGestionnaire(ComparaisonJeuReferenceGestionnaire comparaison, CreerDefinitionGestionnaire creation,
                                            RedigerVersionGestionnaire redaction) {
        this.comparaison = comparaison;
        this.creation = creation;
        this.redaction = redaction;
    }

    /** Nombre de brouillons rédigés. */
    public int traiter(ImporterJeuReferenceCommande commande) {
        ComparaisonJeuReferenceGestionnaire.JeuCompare jeu = comparaison.comparer(commande.locataire())
                .orElseThrow(JeuReferenceAbsent::new);
        Acteur editeur = new Acteur(ComparaisonJeuReferenceGestionnaire.AUTEUR_EDITEUR + jeu.revision());
        var importables = jeu.definitions().stream().filter(definition -> definition.etat().estImportable()).toList();
        importables.forEach(definition -> {
            TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite = definition.traduite();
            UUID id = definition.existante().orElseGet(() -> creation.traiter(new CreerDefinitionCommande(commande.locataire(),
                    traduite.source().code(), traduite.source().libelles(), traduite.programme())).valeur());
            redaction.traiter(new RedigerVersionCommande(commande.locataire(), id, traduite.criteres(), editeur));
        });
        return importables.size();
    }
}
