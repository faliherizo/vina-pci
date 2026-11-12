package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.analytique.application.commande.ReviserIndicateurCommande;
import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;

import java.util.List;

/** Révise la formule d'un indicateur (ST-08, CA-5) : nouvelle version, mêmes contrôles qu'à la création. */
public class ReviserIndicateurGestionnaire {

    private final IndicateurRepository indicateurs;
    private final FabriqueFormuleGestionnaire fabrique;
    private final Horloge horloge;

    public ReviserIndicateurGestionnaire(IndicateurRepository indicateurs, FabriqueFormuleGestionnaire fabrique, Horloge horloge) {
        this.indicateurs = indicateurs;
        this.fabrique = fabrique;
        this.horloge = horloge;
    }

    @ModificationConfiguration(domaine = "analytique.indicateur.reviser", objet = "indicateur")
    public void traiter(ReviserIndicateurCommande commande) {
        Indicateur indicateur = indicateurs.charger(commande.locataire(), new IndicateurId(commande.indicateur()))
                .orElseThrow(IndicateurIntrouvable::new);
        List<ErreurChamp> erreurs = fabrique.erreurs(commande.locataire(), commande.formule());
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        indicateur.reviser(FabriqueFormuleGestionnaire.formule(commande.formule()), new Signature(commande.auteur(), horloge.maintenant()));
        indicateurs.mettreAJour(indicateur);
    }
}
