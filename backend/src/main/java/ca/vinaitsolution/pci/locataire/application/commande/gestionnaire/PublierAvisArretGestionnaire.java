package ca.vinaitsolution.pci.locataire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.commande.PublierAvisArretCommande;
import ca.vinaitsolution.pci.locataire.application.validator.AvisArretValidator;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.domaine.valeur.ContenuAvis;

/** Publie un avis d'arrêt planifié (ST-41) : saisie validée, puis préavis de 24 heures vérifié à l'heure de publication. */
public class PublierAvisArretGestionnaire {

    private final AvisArretValidator validator;
    private final AvisArretRepository avis;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public PublierAvisArretGestionnaire(AvisArretValidator validator, AvisArretRepository avis, GenerateurIdentifiant generateur,
                                        Horloge horloge) {
        this.validator = validator;
        this.avis = avis;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    public AvisArretId traiter(PublierAvisArretCommande commande) {
        ContenuAvis contenu = validator.valider(commande);
        AvisArret publie = AvisArret.publier(new AvisArretId(generateur.nouveau()), contenu, horloge.maintenant());
        avis.ajouter(publie);
        return publie.id();
    }
}
