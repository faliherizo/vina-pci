package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.RevocationCompteOdbcDemande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Révocation d'un compte ODBC du tenant, des deux modes (ST-74, ST-77) : la connexion est aussitôt refusée. Le nom est dans le corps,
 * jamais dans l'URL : celui d'un compte ENTRA est l'adresse professionnelle d'une personne.
 */
@RestController
@RequestMapping(ComptesOdbcController.CHEMIN + "/revocation")
public class RevocationCompteOdbcController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final RevoquerCompteOdbcGestionnaire revocation;

    public RevocationCompteOdbcController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, RevoquerCompteOdbcGestionnaire revocation) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.revocation = revocation;
    }

    @PostMapping
    public ResponseEntity<Void> revoquer(@RequestBody RevocationCompteOdbcDemande demande) {
        revocation.traiter(new RevoquerCompteOdbcCommande(locataire.locataireId(), new NomCompteOdbc(demande.nom()), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
