package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.analytique.api.dto.FormuleDemande;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.commande.ReviserIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.ReviserIndicateurGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Révision de la formule d'un indicateur (ST-08, CA-5) : nouvelle version. */
@RestController
public class RevisionIndicateurController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ReviserIndicateurGestionnaire revision;

    public RevisionIndicateurController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ReviserIndicateurGestionnaire revision) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.revision = revision;
    }

    @PostMapping(IndicateurController.CHEMIN + "/{id}/revision")
    public ResponseEntity<Void> reviser(@PathVariable UUID id, @RequestBody FormuleDemande demande) {
        revision.traiter(new ReviserIndicateurCommande(contexte.locataireId(), id, AnalytiqueMappeur.formule(demande), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
