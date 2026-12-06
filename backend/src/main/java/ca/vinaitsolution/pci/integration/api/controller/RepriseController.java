package ca.vinaitsolution.pci.integration.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.integration.api.dto.RepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.RepriseReponse;
import ca.vinaitsolution.pci.integration.api.mappeur.RepriseApiMappeur;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePortagesCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePortagesGestionnaire;
import ca.vinaitsolution.pci.integration.application.requete.ListerReprisesRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerReprisesGestionnaire;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Reprise du système maison (ST-47, ADR 0050) : gabarit publié, reprise des portages et rapports de toutes les natures. */
@RestController
@RequestMapping(RepriseController.CHEMIN)
public class RepriseController {

    public static final String CHEMIN = "/api/v1/integration/reprises";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ReprendrePortagesGestionnaire reprise;
    private final ListerReprisesGestionnaire liste;

    public RepriseController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, ReprendrePortagesGestionnaire reprise,
                             ListerReprisesGestionnaire liste) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.reprise = reprise;
        this.liste = liste;
    }

    @GetMapping("/gabarit")
    public ResponseEntity<byte[]> gabarit() {
        return RepriseApiMappeur.gabarit(GabaritReprise.portages(), RepriseApiMappeur.GABARIT_PORTAGES);
    }

    @PostMapping("/portages")
    @ResponseStatus(HttpStatus.CREATED)
    public RepriseReponse reprendre(@RequestBody RepriseDemande demande) {
        return RepriseApiMappeur.reprise(reprise.traiter(new ReprendrePortagesCommande(contexte.locataireId(),
                RepriseApiMappeur.contenu(demande), RepriseApiMappeur.saisie(demande), utilisateur.acteur())));
    }

    @GetMapping
    public PageReponse<RepriseReponse> lister(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return RepriseApiMappeur.reprises(liste.traiter(new ListerReprisesRequete(contexte.locataireId(),
                new Pagination(page, taille))));
    }
}
