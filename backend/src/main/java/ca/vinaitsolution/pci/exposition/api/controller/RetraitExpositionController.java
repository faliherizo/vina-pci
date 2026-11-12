package ca.vinaitsolution.pci.exposition.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.exposition.api.dto.RetraitDemande;
import ca.vinaitsolution.pci.exposition.application.commande.RetirerExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RetirerExpositionGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Retrait d'une exposition (ST-03 bis, règle 2) : 400 fin, 404 hors portée, 422 déjà retirée. */
@RestController
public class RetraitExpositionController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RetirerExpositionGestionnaire retrait;

    public RetraitExpositionController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, RetirerExpositionGestionnaire retrait) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.retrait = retrait;
    }

    @PostMapping(ExpositionController.CHEMIN + "/{exposition}/retrait")
    public ResponseEntity<Void> retirer(@PathVariable UUID patient, @PathVariable UUID exposition, @RequestBody RetraitDemande demande) {
        retrait.traiter(new RetirerExpositionCommande(contexte.locataireId(), new RetirerExpositionCommande.Cible(patient, exposition),
                Optional.ofNullable(demande.fin()), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
