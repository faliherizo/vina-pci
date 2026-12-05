package ca.vinaitsolution.pci.extraction.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.extraction.api.dto.CleEmiseReponse;
import ca.vinaitsolution.pci.extraction.api.dto.CleExtractionDemande;
import ca.vinaitsolution.pci.extraction.api.dto.CleExtractionReponse;
import ca.vinaitsolution.pci.extraction.api.mappeur.CleExtractionMappeur;
import ca.vinaitsolution.pci.extraction.application.commande.EmettreCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.EmettreCleExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.requete.ListerClesExtractionRequete;
import ca.vinaitsolution.pci.extraction.application.requete.gestionnaire.ListerClesExtractionGestionnaire;
import ca.vinaitsolution.pci.extraction.application.vue.CleEmiseVue;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Clés d'extraction de la personne connectée (ST-45, ADR 0049) : émission (clé rendue une fois) et liste. */
@RestController
@RequestMapping(CleExtractionController.CHEMIN)
public class CleExtractionController {

    static final String CHEMIN = "/api/v1/extraction/cles";

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final EmettreCleExtractionGestionnaire emission;
    private final ListerClesExtractionGestionnaire liste;

    public CleExtractionController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, EmettreCleExtractionGestionnaire emission,
                                   ListerClesExtractionGestionnaire liste) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.emission = emission;
        this.liste = liste;
    }

    @PostMapping
    public ResponseEntity<CleEmiseReponse> emettre(@RequestBody CleExtractionDemande demande) {
        CleEmiseVue emise = emission.traiter(new EmettreCleExtractionCommande(locataire.locataireId(), Optional.ofNullable(demande.libelle()),
                Optional.ofNullable(demande.joursValidite()), utilisateur.acteur()));
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(CleExtractionMappeur.emise(emise));
    }

    @GetMapping
    public PageReponse<CleExtractionReponse> lister(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int taille) {
        return CleExtractionMappeur.page(liste.traiter(new ListerClesExtractionRequete(locataire.locataireId(), utilisateur.acteur(),
                new Pagination(page, taille))));
    }
}
