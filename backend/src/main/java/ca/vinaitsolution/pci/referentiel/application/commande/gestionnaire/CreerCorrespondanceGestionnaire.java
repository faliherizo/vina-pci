package ca.vinaitsolution.pci.referentiel.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.referentiel.application.commande.CreerCorrespondanceCommande;
import ca.vinaitsolution.pci.referentiel.application.validator.CorrespondanceValidee;
import ca.vinaitsolution.pci.referentiel.application.validator.CreerCorrespondanceValidator;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;

/**
 * Crée une correspondance (MT-04, CA-4 à CA-6). L'unicité de la correspondance en vigueur par origine est garantie par la
 * base (index unique partiel), y compris entre deux administrateurs concurrents.
 */
public class CreerCorrespondanceGestionnaire {

    private final CreerCorrespondanceValidator validator;
    private final CorrespondanceRepository correspondances;
    private final GenerateurIdentifiant generateur;

    public CreerCorrespondanceGestionnaire(CreerCorrespondanceValidator validator,
                                           CorrespondanceRepository correspondances, GenerateurIdentifiant generateur) {
        this.validator = validator;
        this.correspondances = correspondances;
        this.generateur = generateur;
    }

    @ModificationConfiguration(domaine = "referentiel.correspondance.creer")
    public CorrespondanceId traiter(CreerCorrespondanceCommande commande) {
        CorrespondanceValidee demande = validator.valider(commande);
        Correspondance correspondance = demande.cible().correspondre(new CorrespondanceId(generateur.nouveau()),
                commande.catalogue(), demande.origine(), demande.effetDu());
        correspondances.ajouter(correspondance);
        return correspondance.id();
    }
}
