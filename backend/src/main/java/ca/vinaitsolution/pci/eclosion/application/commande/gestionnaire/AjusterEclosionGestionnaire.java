package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.eclosion.application.commande.AjusterEclosionCommande;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.EclosionRepository;

import java.util.List;

/** Ajuste lieux et mesures d'une éclosion ouverte (ST-06, règle 5) ; hors portée : 404 ; clôturée : 422. */
public class AjusterEclosionGestionnaire {

    private final EclosionRepository eclosions;
    private final ContexteEclosionGestionnaire contexte;

    public AjusterEclosionGestionnaire(EclosionRepository eclosions, ContexteEclosionGestionnaire contexte) {
        this.eclosions = eclosions;
        this.contexte = contexte;
    }

    public void traiter(AjusterEclosionCommande commande) {
        Eclosion eclosion = contexte.gerable(commande.locataire(), commande.eclosion());
        List<ErreurChamp> erreurs = contexte.erreursPerimetre(commande.locataire(), commande.perimetre());
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        eclosion.ajuster(contexte.perimetre(commande.perimetre()));
        eclosions.mettreAJour(eclosion);
    }
}
