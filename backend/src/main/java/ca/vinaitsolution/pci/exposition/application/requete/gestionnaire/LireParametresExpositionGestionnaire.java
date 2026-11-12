package ca.vinaitsolution.pci.exposition.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ValeursExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.LireParametresExpositionRequete;
import ca.vinaitsolution.pci.exposition.application.vue.ParametresExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.util.Comparator;

/** Catalogue désigné, types proposés et modes de dénombrement (référentiels bornés). */
public class LireParametresExpositionGestionnaire {

    private final ParametresExpositionRepository parametres;
    private final ValeursCatalogue catalogues;
    private final ValeursExpositionGestionnaire valeurs;

    public LireParametresExpositionGestionnaire(ParametresExpositionRepository parametres, ValeursCatalogue catalogues,
                                                ValeursExpositionGestionnaire valeurs) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.valeurs = valeurs;
    }

    @ReferentielBorne
    public ParametresExpositionVue traiter(LireParametresExpositionRequete requete) {
        LocataireId locataire = requete.locataire();
        ParametresExposition courants = parametres.charger(locataire);
        return new ParametresExpositionVue(courants.types().map(CatalogueRef::valeur), catalogues.catalogues(locataire),
                valeurs.valeurs(locataire, courants.types()), courants.denombrements().modes().entrySet().stream()
                .map(entree -> new ParametresExpositionVue.Denombrement(entree.getKey().valeur(), entree.getValue().name()))
                .sorted(Comparator.comparing(ParametresExpositionVue.Denombrement::typeId)).toList());
    }
}
