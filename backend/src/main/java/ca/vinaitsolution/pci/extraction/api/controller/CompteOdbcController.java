package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcEmisReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CompteOdbcMappeur;
import ca.vinaitsolution.pci.extraction.application.commande.RenouvelerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RenouvelerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rotation du mot de passe d'un compte ODBC du tenant (ST-74) : comptes MOT_DE_PASSE seulement, dont le nom généré (« odbc_… ») ne
 * désigne personne et peut figurer dans l'URL.
 */
@RestController
@RequestMapping(ComptesOdbcController.CHEMIN + "/{nom}")
public class CompteOdbcController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final RenouvelerCompteOdbcGestionnaire renouvellement;

    public CompteOdbcController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, RenouvelerCompteOdbcGestionnaire renouvellement) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.renouvellement = renouvellement;
    }

    @PostMapping("/renouvellement")
    public ResponseEntity<CompteOdbcEmisReponse> renouveler(@PathVariable String nom) {
        CompteOdbcEmisReponse emis = CompteOdbcMappeur.emis(renouvellement.traiter(new RenouvelerCompteOdbcCommande(locataire.locataireId(),
                new NomCompteOdbc(nom), utilisateur.acteur())));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(emis);
    }
}
