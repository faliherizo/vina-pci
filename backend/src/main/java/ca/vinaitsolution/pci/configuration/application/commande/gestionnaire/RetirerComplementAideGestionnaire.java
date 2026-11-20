package ca.vinaitsolution.pci.configuration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.configuration.application.commande.RetirerComplementAideCommande;
import ca.vinaitsolution.pci.configuration.domaine.exception.ComplementAideIntrouvable;
import ca.vinaitsolution.pci.configuration.domaine.port.ComplementAideRepository;
import ca.vinaitsolution.pci.configuration.domaine.valeur.CleEcran;

/** Retire le complément d'aide d'un écran (MT-11, règle 6), journalisé comme configuration ; absent : 404. */
public class RetirerComplementAideGestionnaire {

    private final ComplementAideRepository complements;

    public RetirerComplementAideGestionnaire(ComplementAideRepository complements) {
        this.complements = complements;
    }

    @ModificationConfiguration(domaine = "configuration.aide.retirer")
    public void traiter(RetirerComplementAideCommande commande) {
        if (!complements.retirer(commande.locataire(), new CleEcran(commande.cle()))) {
            throw new ComplementAideIntrouvable();
        }
    }
}
