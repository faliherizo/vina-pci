package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcDemande;
import ca.vinaitsolution.pci.extraction.api.dto.CompteOdbcEmisReponse;
import ca.vinaitsolution.pci.extraction.api.dto.ComptesOdbcReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CompteOdbcMappeur;
import ca.vinaitsolution.pci.extraction.application.commande.CreerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.CreerCompteOdbcGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.ListerComptesOdbcRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerComptesOdbcGestionnaire;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Comptes ODBC du tenant (ST-74, ADR 0064) : liste et création, mot de passe rendu une seule fois et jamais mis en cache. */
@RestController
@RequestMapping(ComptesOdbcController.CHEMIN)
public class ComptesOdbcController {

    static final String CHEMIN = "/api/v1/extraction/comptes-odbc";

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final CreerCompteOdbcGestionnaire creation;
    private final ListerComptesOdbcGestionnaire liste;

    public ComptesOdbcController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, CreerCompteOdbcGestionnaire creation,
                                 ListerComptesOdbcGestionnaire liste) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.creation = creation;
        this.liste = liste;
    }

    @PostMapping
    public ResponseEntity<CompteOdbcEmisReponse> creer(@RequestBody CompteOdbcDemande demande) {
        CompteOdbcEmisReponse emis = CompteOdbcMappeur.emis(creation.traiter(new CreerCompteOdbcCommande(locataire.locataireId(),
                Optional.ofNullable(demande.libelle()), utilisateur.acteur())));
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(emis);
    }

    @GetMapping
    public ComptesOdbcReponse lister() {
        return CompteOdbcMappeur.comptes(liste.traiter(new ListerComptesOdbcRequete(locataire.locataireId())));
    }
}
