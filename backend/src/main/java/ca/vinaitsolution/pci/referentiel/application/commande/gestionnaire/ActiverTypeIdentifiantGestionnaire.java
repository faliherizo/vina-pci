package ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.referentiel.application.commande.ActiverTypeIdentifiantCommande;
import ca.vinaitsolution.pci.referentiel.domaine.entite.TypeIdentifiant;
import ca.vinaitsolution.pci.referentiel.domaine.exception.TypeIdentifiantIntrouvable;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.Justification;

/** Active un type ; l'agrégat exige la justification pour un type de sensibilité élevée (EF-027). */
public class ActiverTypeIdentifiantGestionnaire {

    private final TypeIdentifiantRepository types;

    public ActiverTypeIdentifiantGestionnaire(TypeIdentifiantRepository types) {
        this.types = types;
    }

    @ModificationConfiguration(domaine = "referentiel.type-identifiant.activer", objet = "type")
    public void traiter(ActiverTypeIdentifiantCommande commande) {
        TypeIdentifiant type = types.charger(commande.locataire(), commande.type())
                .orElseThrow(TypeIdentifiantIntrouvable::new);
        type.activer(commande.justification().map(Justification::new));
        types.mettreAJour(type);
    }
}
