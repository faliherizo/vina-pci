package ca.vinaitsolution.pci.laboratoire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.commande.DesignerParametresLaboratoireCommande;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.ParametresLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.laboratoire.domaine.valeur.CodesObservation;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le tenant désigne ses catalogues de laboratoire et ses codes d'observation d'organisme (ST-01 bis, règles 1 et 2). */
public class DesignerParametresLaboratoireGestionnaire {

    static final String CATALOGUE_INCONNU = "laboratoire.parametres.catalogue-inconnu";

    private final ParametresLaboratoireRepository parametres;
    private final ValeursCatalogue catalogues;

    public DesignerParametresLaboratoireGestionnaire(ParametresLaboratoireRepository parametres,
                                                     ValeursCatalogue catalogues) {
        this.parametres = parametres;
        this.catalogues = catalogues;
    }

    @ModificationConfiguration(domaine = "laboratoire.parametres.designer")
    public void traiter(DesignerParametresLaboratoireCommande commande) {
        LocataireId locataire = commande.locataire();
        List<ErreurChamp> erreurs = Stream.concat(
                inconnu(locataire, "catalogueSpecimensId", commande.catalogueSpecimens()).stream(),
                inconnu(locataire, "catalogueOrganismesId", commande.catalogueOrganismes()).stream()).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        ParametresLaboratoire.Designation designation = new ParametresLaboratoire.Designation(
                commande.catalogueSpecimens().map(CatalogueRef::new), commande.catalogueOrganismes().map(CatalogueRef::new),
                new CodesObservation(commande.codesObservation()));
        ParametresLaboratoire courants = parametres.charger(locataire);
        courants.designer(designation);
        parametres.enregistrer(courants);
    }

    private Optional<ErreurChamp> inconnu(LocataireId locataire, String champ, Optional<UUID> catalogue) {
        return catalogue.filter(id -> catalogues.catalogue(locataire, id.toString()).isEmpty())
                .map(id -> new ErreurChamp(champ, CATALOGUE_INCONNU));
    }
}
