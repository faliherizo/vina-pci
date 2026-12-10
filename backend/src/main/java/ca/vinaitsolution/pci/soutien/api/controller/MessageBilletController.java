package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.soutien.api.dto.MessageDemande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreDemandeurCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Réponse du demandeur sur son billet (ST-68, CA-3). */
@RestController
public class MessageBilletController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RepondreDemandeurGestionnaire repondre;

    public MessageBilletController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, RepondreDemandeurGestionnaire repondre) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.repondre = repondre;
    }

    @PostMapping("/api/v1/soutien/billets/{id}/messages")
    public ResponseEntity<Void> repondre(@PathVariable UUID id, @RequestBody MessageDemande demande) {
        repondre.traiter(new RepondreDemandeurCommande(contexte.locataireId(), utilisateur.acteur(), new BilletId(id),
                demande.texte()));
        return ResponseEntity.noContent().build();
    }
}
