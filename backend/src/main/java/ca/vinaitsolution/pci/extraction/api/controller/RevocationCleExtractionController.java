package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCleExtractionGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Révocation d'une clé d'extraction par sa propriétaire (ST-45) : 404 pour la clé d'une autre personne, 422 si déjà révoquée. */
@RestController
public class RevocationCleExtractionController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final RevoquerCleExtractionGestionnaire revocation;

    public RevocationCleExtractionController(ContexteLocataire locataire, ContexteUtilisateur utilisateur,
                                             RevoquerCleExtractionGestionnaire revocation) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.revocation = revocation;
    }

    @PostMapping(CleExtractionController.CHEMIN + "/{cle}/revocation")
    public ResponseEntity<Void> revoquer(@PathVariable UUID cle) {
        revocation.traiter(new RevoquerCleExtractionCommande(locataire.locataireId(), cle, utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
