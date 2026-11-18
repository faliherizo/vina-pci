package ca.vinaitsolution.pci.locataire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.locataire.application.commande.DefinirTarifOffreCommande;
import ca.vinaitsolution.pci.locataire.application.validator.TarifValidator;
import ca.vinaitsolution.pci.locataire.domaine.entite.Offre;
import ca.vinaitsolution.pci.locataire.domaine.exception.OffreIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.OffreRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.TarifOffre;

/** Fixe le tarif d'une offre (MT-10 c, règle 1) ; seules les préfactures calculées ensuite en tiennent compte. */
public class DefinirTarifOffreGestionnaire {

    private final TarifValidator validator;
    private final OffreRepository offres;

    public DefinirTarifOffreGestionnaire(TarifValidator validator, OffreRepository offres) {
        this.validator = validator;
        this.offres = offres;
    }

    public void traiter(DefinirTarifOffreCommande commande) {
        TarifOffre tarif = validator.valider(commande);
        Offre offre = offres.charger(commande.offre()).orElseThrow(OffreIntrouvable::new);
        offre.tarifer(tarif);
        offres.mettreAJour(offre);
    }
}
