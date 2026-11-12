package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerCataloguesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le tenant désigne ses catalogues des états et des motifs de décision (ST-02, règle 6, CA-7) ; aucun état n'est figé. */
public class DesignerCataloguesWorkflowGestionnaire {

    private final ParametresSurveillanceRepository parametres;
    private final ValeursDesigneesGestionnaire valeurs;

    public DesignerCataloguesWorkflowGestionnaire(ParametresSurveillanceRepository parametres, ValeursDesigneesGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "surveillance.parametres.workflow-catalogues")
    public void traiter(DesignerCataloguesWorkflowCommande commande) {
        List<ErreurChamp> erreurs = Stream.of(erreur(commande, commande.etats(), "catalogueEtatsId"),
                erreur(commande, commande.motifs(), "catalogueMotifsId")).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        ParametresSurveillance courants = parametres.charger(commande.locataire());
        courants.configurer(courants.workflow().avecCatalogues(commande.etats().map(CatalogueRef::new),
                commande.motifs().map(CatalogueRef::new)));
        parametres.enregistrer(courants);
    }

    private Optional<ErreurChamp> erreur(DesignerCataloguesWorkflowCommande commande, Optional<UUID> catalogue, String champ) {
        return catalogue.filter(id -> !valeurs.existe(commande.locataire(), id))
                .map(inconnu -> new ErreurChamp(champ, DesignerParametresSurveillanceGestionnaire.CATALOGUE_INCONNU));
    }
}
