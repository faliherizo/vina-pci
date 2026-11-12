package ca.vinaitsolution.pci.precaution.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.DesignerParametresPrecautionCommande;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le tenant désigne ses catalogues de types, de motifs et de motifs de levée (ST-04, CA-7) : aucun nom n'est figé. */
public class DesignerParametresPrecautionGestionnaire {

    static final String CATALOGUE_INCONNU = "precaution.parametres.catalogue-inconnu";

    private final ParametresPrecautionRepository parametres;
    private final ValeursCatalogue catalogues;

    public DesignerParametresPrecautionGestionnaire(ParametresPrecautionRepository parametres, ValeursCatalogue catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @ModificationConfiguration(domaine = "precaution.parametres.designer")
    public void traiter(DesignerParametresPrecautionCommande commande) {
        LocataireId locataire = commande.locataire();
        List<ErreurChamp> erreurs = Stream.of(inconnu(locataire, "catalogueTypesId", commande.types()),
                inconnu(locataire, "catalogueMotifsId", commande.motifs()),
                inconnu(locataire, "catalogueMotifsLeveeId", commande.motifsLevee())).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        ParametresPrecaution courants = parametres.charger(locataire);
        courants.designer(new ParametresPrecaution.Designation(commande.types().map(CatalogueRef::new),
                commande.motifs().map(CatalogueRef::new), commande.motifsLevee().map(CatalogueRef::new)));
        parametres.enregistrer(courants);
    }

    private Optional<ErreurChamp> inconnu(LocataireId locataire, String champ, Optional<UUID> catalogue) {
        return catalogue.filter(id -> catalogues.catalogue(locataire, id.toString()).isEmpty())
                .map(id -> new ErreurChamp(champ, CATALOGUE_INCONNU));
    }
}
