package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.soutien.api.dto.MessageEditeurDemande;
import ca.vinaitsolution.pci.soutien.api.dto.PrioriteDemande;
import ca.vinaitsolution.pci.soutien.api.dto.StatutDemande;
import ca.vinaitsolution.pci.soutien.application.commande.ChangerStatutBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.ReclasserBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreEditeurCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ChangerStatutBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ReclasserBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreEditeurGestionnaire;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Traitement d'un billet par le soutien de l'éditeur (ST-68, CA-5) : réponse, reclassement, résolution ou fermeture. */
@RestController
@RequestMapping("/api/v1/plateforme/billets/{id}")
public class TraitementBilletController {

    private final RepondreEditeurGestionnaire repondre;
    private final ReclasserBilletGestionnaire reclasser;
    private final ChangerStatutBilletGestionnaire statut;

    public TraitementBilletController(RepondreEditeurGestionnaire repondre, ReclasserBilletGestionnaire reclasser,
                                      ChangerStatutBilletGestionnaire statut) {
        this.repondre = repondre;
        this.reclasser = reclasser;
        this.statut = statut;
    }

    @PostMapping("/messages")
    public ResponseEntity<Void> repondre(@PathVariable UUID id, @RequestBody MessageEditeurDemande demande) {
        repondre.traiter(new RepondreEditeurCommande(new BilletId(id), demande.texte(), demande.attendreDemandeur()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/priorite")
    public ResponseEntity<Void> reclasser(@PathVariable UUID id, @RequestBody PrioriteDemande demande) {
        reclasser.traiter(new ReclasserBilletCommande(new BilletId(id), demande.priorite()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/statut")
    public ResponseEntity<Void> changerStatut(@PathVariable UUID id, @RequestBody StatutDemande demande) {
        statut.traiter(new ChangerStatutBilletCommande(new BilletId(id), demande.statut()));
        return ResponseEntity.noContent().build();
    }
}
