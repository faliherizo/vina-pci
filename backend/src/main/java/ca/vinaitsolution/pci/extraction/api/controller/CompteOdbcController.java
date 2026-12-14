package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcEmisReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CompteOdbcMappeur;
import ca.vinaitsolution.pci.extraction.application.commande.RenouvelerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RevoquerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Rotation du mot de passe et révocation d'un compte ODBC du tenant (ST-74). */
@RestController
@RequestMapping(ComptesOdbcController.CHEMIN + "/{nom}")
public class CompteOdbcController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final RenouvelerCompteOdbcGestionnaire renouvellement;
    private final RevoquerCompteOdbcGestionnaire revocation;

    public CompteOdbcController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, RenouvelerCompteOdbcGestionnaire renouvellement,
                                RevoquerCompteOdbcGestionnaire revocation) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.renouvellement = renouvellement;
        this.revocation = revocation;
    }

    @PostMapping("/renouvellement")
    public ResponseEntity<CompteOdbcEmisReponse> renouveler(@PathVariable String nom) {
        CompteOdbcEmisReponse emis = CompteOdbcMappeur.emis(renouvellement.traiter(new RenouvelerCompteOdbcCommande(locataire.locataireId(),
                new NomCompteOdbc(nom), utilisateur.acteur())));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(emis);
    }

    @PostMapping("/revocation")
    public ResponseEntity<Void> revoquer(@PathVariable String nom) {
        revocation.traiter(new RevoquerCompteOdbcCommande(locataire.locataireId(), new NomCompteOdbc(nom), utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
