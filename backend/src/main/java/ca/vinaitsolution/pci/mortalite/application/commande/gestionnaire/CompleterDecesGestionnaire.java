package ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.mortalite.application.commande.CompleterDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.validator.ConstatDecesValidation;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesIntrouvable;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Complète la cause et l'imputabilité d'un décès actif, reçu de l'ADT ou saisi (ST-34, R-8, ADR 0044) : décès du patient dans la
 * portée (sinon 404), cause et imputabilité valides (toutes les erreurs ensemble), décès retiré refusé (422). La date ne change pas.
 */
public class CompleterDecesGestionnaire {

    private final DecesRepository deces;
    private final PorteeUtilisateur portee;
    private final Horloge horloge;

    public CompleterDecesGestionnaire(DecesRepository deces, PorteeUtilisateur portee, Horloge horloge) {
        this.deces = deces;
        this.portee = portee;
        this.horloge = horloge;
    }

    public void traiter(CompleterDecesCommande commande) {
        Deces cible = deces.charger(commande.locataire(), new DecesId(commande.cible().deces()))
                .filter(trouve -> trouve.patient().valeur().equals(commande.cible().patient()))
                .filter(trouve -> portee.autorise(PermissionMortalite.DECLARER.code(), trouve.constat().installation().valeur().toString()))
                .orElseThrow(DecesIntrouvable::new);
        CompleterDecesCommande.Saisie saisie = commande.saisie();
        List<ErreurChamp> erreurs = Stream.of(ConstatDecesValidation.erreurCause(saisie.cause()),
                ConstatDecesValidation.erreurImputabilite(saisie.imputabilite())).flatMap(Optional::stream).toList();
        if (!erreurs.isEmpty()) {
            throw new ValidationEchouee(erreurs);
        }
        cible.completer(new Cause(saisie.cause().orElseThrow()), Imputabilite.parNom(saisie.imputabilite().orElseThrow()).orElseThrow(),
                new Signature(commande.auteur(), horloge.maintenant()));
        deces.mettreAJour(cible);
    }
}
