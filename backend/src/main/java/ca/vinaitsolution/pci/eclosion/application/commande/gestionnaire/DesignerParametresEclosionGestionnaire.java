package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.eclosion.application.commande.DesignerParametresEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.vue.CataloguesEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le tenant désigne ses catalogues : catégories, agents, mesures et programmes (ST-06, ADR 0005). */
public class DesignerParametresEclosionGestionnaire {

    static final String CATALOGUE_INCONNU = "eclosion.parametres.catalogue-inconnu";

    private final ParametresEclosionRepository parametres;
    private final ValeursEclosionGestionnaire valeurs;

    public DesignerParametresEclosionGestionnaire(ParametresEclosionRepository parametres, ValeursEclosionGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "eclosion.parametres.designer")
    public void traiter(DesignerParametresEclosionCommande commande) {
        CataloguesEclosionVue catalogues = commande.catalogues();
        List<ErreurChamp> erreurs = Stream.of(erreur(commande, catalogues.categories(), "catalogueCategoriesId"),
                erreur(commande, catalogues.agents(), "catalogueAgentsId"),
                erreur(commande, catalogues.mesures(), "catalogueMesuresId"),
                erreur(commande, catalogues.programmes(), "catalogueProgrammesId")).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        ParametresEclosion courants = parametres.charger(commande.locataire());
        courants.designer(new ParametresEclosion.Designation(catalogues.categories().map(CatalogueRef::new),
                catalogues.agents().map(CatalogueRef::new), catalogues.mesures().map(CatalogueRef::new),
                catalogues.programmes().map(CatalogueRef::new)));
        parametres.enregistrer(courants);
    }

    private Optional<ErreurChamp> erreur(DesignerParametresEclosionCommande commande, Optional<UUID> catalogue, String champ) {
        return catalogue.filter(id -> !valeurs.existe(commande.locataire(), id)).map(inconnu -> new ErreurChamp(champ, CATALOGUE_INCONNU));
    }
}
