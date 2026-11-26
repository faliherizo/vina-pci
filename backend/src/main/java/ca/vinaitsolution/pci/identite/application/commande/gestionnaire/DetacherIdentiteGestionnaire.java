package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.identite.application.commande.DetacherIdentiteCommande;
import ca.vinaitsolution.pci.identite.domaine.entite.IdentiteExterne;
import ca.vinaitsolution.pci.identite.domaine.exception.IdentiteExterneIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.port.IdentiteExterneRepository;

/** Détache une identité externe d'un compte ; la session suivante de la personne n'a plus de compte. */
public class DetacherIdentiteGestionnaire {

    private final IdentiteExterneRepository identites;

    public DetacherIdentiteGestionnaire(IdentiteExterneRepository identites) {
        this.identites = identites;
    }

    @ModificationConfiguration(domaine = "identite.externe.detacher", objet = "identite")
    public void traiter(DetacherIdentiteCommande commande) {
        IdentiteExterne identite = identites.charger(commande.locataire(), commande.identite())
                .filter(trouvee -> trouvee.utilisateur().equals(commande.utilisateur())).orElseThrow(IdentiteExterneIntrouvable::new);
        identites.retirer(identite);
    }
}
