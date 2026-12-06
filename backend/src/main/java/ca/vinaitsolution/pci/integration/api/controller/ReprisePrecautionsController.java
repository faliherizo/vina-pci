package ca.vinaitsolution.pci.integration.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.integration.api.dto.RepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.RepriseReponse;
import ca.vinaitsolution.pci.integration.api.mappeur.RepriseApiMappeur;
import ca.vinaitsolution.pci.integration.application.commande.ReprendrePrecautionsCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendrePrecautionsGestionnaire;
import ca.vinaitsolution.pci.integration.domaine.service.GabaritReprise;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reprise des précautions additionnelles du système maison (ST-48, ADR 0050) : gabarit publié et reprise ; l'historique et les lignes
 * rejetées sont ceux de toutes les natures ({@link RepriseController}, {@link RejetsRepriseController}).
 */
@RestController
@RequestMapping(ReprisePrecautionsController.CHEMIN)
public class ReprisePrecautionsController {

    public static final String CHEMIN = RepriseController.CHEMIN + "/precautions";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ReprendrePrecautionsGestionnaire reprise;

    public ReprisePrecautionsController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                        ReprendrePrecautionsGestionnaire reprise) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.reprise = reprise;
    }

    @GetMapping("/gabarit")
    public ResponseEntity<byte[]> gabaritPrecautions() {
        return RepriseApiMappeur.gabarit(GabaritReprise.precautions(), RepriseApiMappeur.GABARIT_PRECAUTIONS);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepriseReponse reprendrePrecautions(@RequestBody RepriseDemande demande) {
        return RepriseApiMappeur.reprise(reprise.traiter(new ReprendrePrecautionsCommande(contexte.locataireId(),
                RepriseApiMappeur.contenu(demande), RepriseApiMappeur.saisie(demande), utilisateur.acteur())));
    }
}
