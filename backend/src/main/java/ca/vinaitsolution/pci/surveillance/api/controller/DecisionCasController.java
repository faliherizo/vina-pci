package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.surveillance.api.dto.DecisionCasDemande;
import ca.vinaitsolution.pci.surveillance.api.mappeur.CasMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.DeciderCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeciderCasGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Décision humaine sur un cas (ST-02, CA-1 à CA-4) : 422 transition interdite, 409 version périmée. */
@RestController
public class DecisionCasController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final DeciderCasGestionnaire decision;

    public DecisionCasController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, DeciderCasGestionnaire decision) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.decision = decision;
    }

    @PostMapping(CasController.CHEMIN + "/{id}/decisions")
    public ResponseEntity<Void> decider(@PathVariable UUID id, @RequestBody DecisionCasDemande demande) {
        decision.traiter(new DeciderCasCommande(contexte.locataireId(), id, CasMappeur.version(demande.version()),
                new DeciderCasCommande.Choix(Optional.ofNullable(demande.etatId()), Optional.ofNullable(demande.motifId())),
                utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
