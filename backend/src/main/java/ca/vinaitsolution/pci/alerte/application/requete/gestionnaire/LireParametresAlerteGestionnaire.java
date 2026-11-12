package ca.vinaitsolution.pci.alerte.application.requete.gestionnaire;

import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ValeursAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.LireParametresAlerteRequete;
import ca.vinaitsolution.pci.alerte.application.vue.ParametresAlerteVue;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

/** Catalogues désignés et valeurs proposées : agents et motifs de fin (référentiels bornés). */
public class LireParametresAlerteGestionnaire {

    private final ParametresAlerteRepository parametres;
    private final ValeursCatalogue catalogues;
    private final ValeursAlerteGestionnaire valeurs;

    public LireParametresAlerteGestionnaire(ParametresAlerteRepository parametres, ValeursCatalogue catalogues,
                                            ValeursAlerteGestionnaire valeurs) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.valeurs = valeurs;
    }

    @ReferentielBorne
    public ParametresAlerteVue traiter(LireParametresAlerteRequete requete) {
        LocataireId locataire = requete.locataire();
        ParametresAlerte.Designation designation = parametres.charger(locataire).designation();
        return new ParametresAlerteVue(designation.agents().map(CatalogueRef::valeur), designation.motifsFin().map(CatalogueRef::valeur),
                catalogues.catalogues(locataire), new ParametresAlerteVue.Valeurs(valeurs.valeurs(locataire, designation.agents()),
                valeurs.valeurs(locataire, designation.motifsFin())));
    }
}
