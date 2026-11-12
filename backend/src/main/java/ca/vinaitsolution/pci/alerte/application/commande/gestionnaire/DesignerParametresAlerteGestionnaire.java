package ca.vinaitsolution.pci.alerte.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.alerte.application.commande.DesignerParametresAlerteCommande;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le tenant désigne ses catalogues des agents (BMR) et des motifs de fin de portage (ST-05, ADR 0005). */
public class DesignerParametresAlerteGestionnaire {

    static final String CATALOGUE_INCONNU = "alerte.parametres.catalogue-inconnu";

    private final ParametresAlerteRepository parametres;
    private final ValeursAlerteGestionnaire valeurs;

    public DesignerParametresAlerteGestionnaire(ParametresAlerteRepository parametres, ValeursAlerteGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "alerte.parametres.designer")
    public void traiter(DesignerParametresAlerteCommande commande) {
        List<ErreurChamp> erreurs = Stream.of(erreur(commande, commande.agents(), "catalogueAgentsId"),
                erreur(commande, commande.motifsFin(), "catalogueMotifsFinId")).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        ParametresAlerte courants = parametres.charger(commande.locataire());
        courants.designer(new ParametresAlerte.Designation(commande.agents().map(CatalogueRef::new),
                commande.motifsFin().map(CatalogueRef::new)));
        parametres.enregistrer(courants);
    }

    private Optional<ErreurChamp> erreur(DesignerParametresAlerteCommande commande, Optional<UUID> catalogue, String champ) {
        return catalogue.filter(id -> !valeurs.existe(commande.locataire(), id)).map(inconnu -> new ErreurChamp(champ, CATALOGUE_INCONNU));
    }
}
