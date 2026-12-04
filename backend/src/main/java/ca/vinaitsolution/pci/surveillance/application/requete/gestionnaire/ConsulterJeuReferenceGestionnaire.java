package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ComparaisonJeuReferenceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.ConsulterJeuReferenceRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.EtatJeuReferenceVue;

import java.util.Optional;

/** État du jeu de référence au regard du tenant (ST-31, R-3) ; vide si l'installation n'a aucun jeu. */
public class ConsulterJeuReferenceGestionnaire {

    private final ComparaisonJeuReferenceGestionnaire comparaison;

    public ConsulterJeuReferenceGestionnaire(ComparaisonJeuReferenceGestionnaire comparaison) {
        this.comparaison = comparaison;
    }

    public Optional<EtatJeuReferenceVue> traiter(ConsulterJeuReferenceRequete requete) {
        return comparaison.comparer(requete.locataire()).map(jeu -> new EtatJeuReferenceVue(jeu.revision(),
                jeu.definitions().stream().map(definition -> new EtatJeuReferenceVue.Definition(
                        definition.traduite().source().code(), definition.traduite().source().libelles(), definition.etat(),
                        definition.traduite().manquants())).toList()));
    }
}
