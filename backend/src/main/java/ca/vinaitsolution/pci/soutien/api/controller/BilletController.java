package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.soutien.api.dto.IdentifiantBilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.ResumeBilletReponse;
import ca.vinaitsolution.pci.soutien.api.dto.SignalementDemande;
import ca.vinaitsolution.pci.soutien.api.mappeur.SoutienMappeur;
import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.SignalerBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsDemandeurGestionnaire;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Signalement d'un problème (ST-68, CA-1) et billets de la personne connectée (CA-3). */
@RestController
@RequestMapping("/api/v1/soutien/billets")
public class BilletController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final SignalerBilletGestionnaire signaler;
    private final ListerBilletsDemandeurGestionnaire liste;

    public BilletController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, SignalerBilletGestionnaire signaler,
                            ListerBilletsDemandeurGestionnaire liste) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.signaler = signaler;
        this.liste = liste;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IdentifiantBilletReponse signaler(@RequestBody SignalementDemande demande) {
        return new IdentifiantBilletReponse(signaler.traiter(new SignalerBilletCommande(contexte.locataireId(),
                utilisateur.acteur(), SoutienMappeur.saisie(demande))).valeur());
    }

    @GetMapping
    public PageReponse<ResumeBilletReponse> lister(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return SoutienMappeur.billets(liste.traiter(new ListerBilletsDemandeurRequete(contexte.locataireId(), utilisateur.acteur(),
                new Pagination(page, taille))));
    }
}
