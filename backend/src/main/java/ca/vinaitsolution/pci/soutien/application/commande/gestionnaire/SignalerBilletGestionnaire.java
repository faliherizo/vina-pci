package ca.vinaitsolution.pci.soutien.application.commande.gestionnaire;

import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.application.validator.SaisieValidee;
import ca.vinaitsolution.pci.soutien.application.validator.SaisieBilletValidator;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Signalement;

import java.time.Instant;
import java.util.Optional;

/** Signalement d'un problème par une personne du tenant (ST-68, CA-1) : validé, échéances de l'annexe 5, capture chiffrée. */
public class SignalerBilletGestionnaire {

    private final SaisieBilletValidator validateur;
    private final BilletRepository billets;
    private final ChiffrementCapture chiffrement;
    private final OutilsSoutienGestionnaire outils;

    public SignalerBilletGestionnaire(SaisieBilletValidator validateur, BilletRepository billets, ChiffrementCapture chiffrement,
                                      OutilsSoutienGestionnaire outils) {
        this.validateur = validateur;
        this.billets = billets;
        this.chiffrement = chiffrement;
        this.outils = outils;
    }

    public BilletId traiter(SignalerBilletCommande commande) {
        SaisieValidee valide = validateur.valider(commande.saisie());
        BilletId id = new BilletId(outils.identifiants().nouveau());
        Instant maintenant = outils.maintenant();
        Signalement signalement = new Signalement(commande.locataire(), commande.demandeur(), valide.contenu(), maintenant);
        Billet billet = Billet.ouvrir(id, signalement, valide.priorite(), outils.echeances(valide.priorite(), maintenant));
        Optional<CaptureChiffree> capture = valide.capture().map(image -> chiffrement.chiffrer(commande.locataire(), id, image));
        billets.ajouter(billet, capture);
        return id;
    }
}
