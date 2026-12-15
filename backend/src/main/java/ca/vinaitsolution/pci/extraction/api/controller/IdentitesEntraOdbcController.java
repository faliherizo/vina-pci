package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcRattacheReponse;
import ca.vinaitsolution.pci.extraction.api.dto.IdentiteEntraDemande;
import ca.vinaitsolution.pci.extraction.application.commande.RattacherIdentiteEntraCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.RattacherIdentiteEntraGestionnaire;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Rattachement d'une identité Entra ID comme compte ODBC du tenant (ST-77, ADR 0064) : aucun secret n'est rendu. */
@RestController
@RequestMapping(ComptesOdbcController.CHEMIN + "/identites-entra")
public class IdentitesEntraOdbcController {

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final RattacherIdentiteEntraGestionnaire rattachement;

    public IdentitesEntraOdbcController(ContexteLocataire locataire, ContexteUtilisateur utilisateur,
                                        RattacherIdentiteEntraGestionnaire rattachement) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.rattachement = rattachement;
    }

    @PostMapping
    public ResponseEntity<CompteOdbcRattacheReponse> rattacher(@RequestBody IdentiteEntraDemande demande) {
        String nom = rattachement.traiter(new RattacherIdentiteEntraCommande(locataire.locataireId(), Optional.ofNullable(demande.identite()),
                Optional.ofNullable(demande.libelle()), utilisateur.acteur())).valeur();
        return ResponseEntity.status(HttpStatus.CREATED).body(new CompteOdbcRattacheReponse(nom));
    }
}
