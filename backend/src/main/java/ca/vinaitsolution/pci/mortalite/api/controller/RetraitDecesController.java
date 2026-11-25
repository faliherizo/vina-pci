package ca.vinaitsolution.pci.mortalite.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.mortalite.application.commande.RetirerDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RetirerDecesGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Retrait d'une déclaration de décès erronée (ST-22, règle 2) : 404 hors portée, 422 déjà retirée. */
@RestController
public class RetraitDecesController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final RetirerDecesGestionnaire retrait;

    public RetraitDecesController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, RetirerDecesGestionnaire retrait) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.retrait = retrait;
    }

    @PostMapping(DecesController.CHEMIN + "/{deces}/retrait")
    public ResponseEntity<Void> retirer(@PathVariable UUID patient, @PathVariable UUID deces) {
        retrait.traiter(new RetirerDecesCommande(contexte.locataireId(), patient, deces, utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
