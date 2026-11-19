package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirSeuilNosocomialCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;

/** Fixe ou retire le seuil d'acquisition nosocomiale (ST-17, règle 4) ; s'applique aux cas créés ensuite (ADR 0025). */
public class DefinirSeuilNosocomialGestionnaire {

    private final ParametresSurveillanceRepository parametres;

    public DefinirSeuilNosocomialGestionnaire(ParametresSurveillanceRepository parametres) {
        this.parametres = parametres;
    }

    @ModificationConfiguration(domaine = "surveillance.parametres.acquisition")
    public void traiter(DefinirSeuilNosocomialCommande commande) {
        ParametresSurveillance courants = parametres.charger(commande.locataire());
        courants.fixerSeuilNosocomial(commande.heures());
        parametres.enregistrer(courants);
    }
}
