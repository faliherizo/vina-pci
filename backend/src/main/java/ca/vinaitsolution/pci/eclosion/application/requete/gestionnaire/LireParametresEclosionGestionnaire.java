package ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ValeursEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.LireParametresEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.vue.CataloguesEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.ParametresEclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

/** Catalogues désignés, valeurs proposées et règles de signal (référentiels bornés). */
public class LireParametresEclosionGestionnaire {

    private final ParametresEclosionRepository parametres;
    private final ValeursCatalogue catalogues;
    private final ValeursEclosionGestionnaire valeurs;

    public LireParametresEclosionGestionnaire(ParametresEclosionRepository parametres, ValeursCatalogue catalogues,
                                              ValeursEclosionGestionnaire valeurs) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.valeurs = valeurs;
    }

    @ReferentielBorne
    public ParametresEclosionVue traiter(LireParametresEclosionRequete requete) {
        LocataireId locataire = requete.locataire();
        ParametresEclosion courants = parametres.charger(locataire);
        ParametresEclosion.Designation designation = courants.designation();
        return new ParametresEclosionVue(new CataloguesEclosionVue(designation.categories().map(CatalogueRef::valeur),
                designation.agents().map(CatalogueRef::valeur), designation.mesures().map(CatalogueRef::valeur),
                designation.programmes().map(CatalogueRef::valeur)), catalogues.catalogues(locataire),
                new ParametresEclosionVue.Valeurs(valeurs.valeurs(locataire, designation.categories()),
                        valeurs.valeurs(locataire, designation.agents()), valeurs.valeurs(locataire, designation.mesures()),
                        valeurs.valeurs(locataire, designation.programmes())),
                courants.regles().regles().stream().map(regle -> new ParametresEclosionVue.Regle(regle.programme().valeur(),
                        regle.seuil(), regle.fenetreJours())).toList());
    }
}
