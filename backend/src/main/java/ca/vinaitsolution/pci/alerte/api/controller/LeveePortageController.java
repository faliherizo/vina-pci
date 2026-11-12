package ca.vinaitsolution.pci.alerte.api.controller;

import ca.vinaitsolution.pci.alerte.api.dto.LeveePortageDemande;
import ca.vinaitsolution.pci.alerte.application.commande.LeverPortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.LeverPortageGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Levée d'un portage (ST-05, règle 6) : 400 fin ou motif, 422 déjà levé. */
@RestController
public class LeveePortageController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final LeverPortageGestionnaire levee;

    public LeveePortageController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, LeverPortageGestionnaire levee) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.levee = levee;
    }

    @PostMapping(PortageController.CHEMIN + "/{portage}/levee")
    public ResponseEntity<Void> lever(@PathVariable UUID patient, @PathVariable UUID portage,
                                      @RequestBody LeveePortageDemande demande) {
        levee.traiter(new LeverPortageCommande(contexte.locataireId(), new LeverPortageCommande.Cible(patient, portage),
                Optional.ofNullable(demande.fin()), Optional.ofNullable(demande.motifFinId()), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
