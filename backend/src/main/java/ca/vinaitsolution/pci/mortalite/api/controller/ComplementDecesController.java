package ca.vinaitsolution.pci.mortalite.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.mortalite.api.dto.ComplementDecesDemande;
import ca.vinaitsolution.pci.mortalite.application.commande.CompleterDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.CompleterDecesGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Complément de la cause et de l'imputabilité d'un décès actif (ST-34, R-8) : 404 hors portée, 422 décès retiré. */
@RestController
public class ComplementDecesController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final CompleterDecesGestionnaire complement;

    public ComplementDecesController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, CompleterDecesGestionnaire complement) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.complement = complement;
    }

    @PostMapping(DecesController.CHEMIN + "/{deces}/complement")
    public ResponseEntity<Void> completer(@PathVariable UUID patient, @PathVariable UUID deces, @RequestBody ComplementDecesDemande demande) {
        complement.traiter(new CompleterDecesCommande(contexte.locataireId(), new CompleterDecesCommande.Cible(patient, deces),
                new CompleterDecesCommande.Saisie(Optional.ofNullable(demande.cause()), Optional.ofNullable(demande.imputabilite())),
                utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
