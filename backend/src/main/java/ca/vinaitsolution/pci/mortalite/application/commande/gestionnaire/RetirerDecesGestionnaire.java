package ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.mortalite.application.commande.RetirerDecesCommande;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesIntrouvable;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;

/** Retire une déclaration de décès erronée (ST-22, règle 2, CA-6) : 404 hors du patient ou de la portée, 422 si déjà retirée. */
public class RetirerDecesGestionnaire {

    private final DecesRepository deces;
    private final PorteeUtilisateur portee;
    private final Horloge horloge;

    public RetirerDecesGestionnaire(DecesRepository deces, PorteeUtilisateur portee, Horloge horloge) {
        this.deces = deces;
        this.portee = portee;
        this.horloge = horloge;
    }

    public void traiter(RetirerDecesCommande commande) {
        Deces cible = deces.charger(commande.locataire(), new DecesId(commande.deces()))
                .filter(trouve -> trouve.patient().valeur().equals(commande.patient()))
                .filter(trouve -> portee.autorise(PermissionMortalite.DECLARER.code(), trouve.constat().installation().valeur().toString()))
                .orElseThrow(DecesIntrouvable::new);
        cible.retirer(new Signature(commande.auteur(), horloge.maintenant()));
        deces.mettreAJour(cible);
    }
}
