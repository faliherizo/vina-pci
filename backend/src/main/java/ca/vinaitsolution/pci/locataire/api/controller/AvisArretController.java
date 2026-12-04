package ca.vinaitsolution.pci.locataire.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.api.dto.AvisArretDemande;
import ca.vinaitsolution.pci.locataire.api.dto.AvisArretReponse;
import ca.vinaitsolution.pci.locataire.api.dto.IdentifiantReponse;
import ca.vinaitsolution.pci.locataire.api.mappeur.AvisArretApiMappeur;
import ca.vinaitsolution.pci.locataire.application.commande.RetirerAvisArretCommande;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.PublierAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.commande.gestionnaire.RetirerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.ListerAvisArretRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerAvisArretGestionnaire;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/** Avis d'arrêt planifié de la console plateforme (ST-41) : liste, publication, retrait. */
@RestController
@RequestMapping(AvisArretController.CHEMIN)
public class AvisArretController {

    static final String CHEMIN = "/api/v1/plateforme/arrets";

    private final ListerAvisArretGestionnaire liste;
    private final PublierAvisArretGestionnaire publication;
    private final RetirerAvisArretGestionnaire retrait;

    public AvisArretController(ListerAvisArretGestionnaire liste, PublierAvisArretGestionnaire publication,
                               RetirerAvisArretGestionnaire retrait) {
        this.liste = liste;
        this.publication = publication;
        this.retrait = retrait;
    }

    @GetMapping
    public PageReponse<AvisArretReponse> lister(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return AvisArretApiMappeur.page(liste.traiter(new ListerAvisArretRequete(new Pagination(page, taille))));
    }

    @PostMapping
    public ResponseEntity<IdentifiantReponse> publier(@RequestBody AvisArretDemande demande) {
        AvisArretId id = publication.traiter(AvisArretApiMappeur.commande(demande));
        return ResponseEntity.created(URI.create(CHEMIN + "/" + id.valeur())).body(new IdentifiantReponse(id.valeur()));
    }

    @PostMapping("/{id}/retrait")
    public ResponseEntity<Void> retirer(@PathVariable UUID id) {
        retrait.traiter(new RetirerAvisArretCommande(new AvisArretId(id)));
        return ResponseEntity.noContent().build();
    }
}
