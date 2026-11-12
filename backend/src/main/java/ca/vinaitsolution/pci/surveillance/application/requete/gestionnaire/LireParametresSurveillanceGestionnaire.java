package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireParametresSurveillanceRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.ParametresSurveillanceVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Paramètres de surveillance et valeurs proposées : programmes, organismes et spécimens (référentiels bornés). */
public class LireParametresSurveillanceGestionnaire {

    private final ParametresSurveillanceRepository parametres;
    private final ValeursCatalogue catalogues;
    private final CataloguesLaboratoire laboratoire;

    public LireParametresSurveillanceGestionnaire(ParametresSurveillanceRepository parametres, ValeursCatalogue catalogues,
                                                  CataloguesLaboratoire laboratoire) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.laboratoire = laboratoire;
    }

    @ReferentielBorne
    public ParametresSurveillanceVue traiter(LireParametresSurveillanceRequete requete) {
        LocataireId locataire = requete.locataire();
        Optional<String> programmes = parametres.charger(locataire).programmes().map(catalogue -> catalogue.valeur().toString());
        return new ParametresSurveillanceVue(programmes.map(UUID::fromString), catalogues.catalogues(locataire),
                new ParametresSurveillanceVue.Valeurs(valeurs(locataire, programmes),
                        valeurs(locataire, laboratoire.catalogueOrganismes(locataire)),
                        valeurs(locataire, laboratoire.catalogueSpecimens(locataire))));
    }

    private List<ValeurCatalogueVue> valeurs(LocataireId locataire, Optional<String> catalogue) {
        return catalogue.map(id -> catalogues.valeurs(locataire, id)).orElse(List.of());
    }
}
