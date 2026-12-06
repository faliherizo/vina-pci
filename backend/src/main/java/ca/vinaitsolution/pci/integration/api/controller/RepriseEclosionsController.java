package ca.vinaitsolution.pci.integration.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.integration.api.dto.RepriseDemande;
import ca.vinaitsolution.pci.integration.api.dto.RepriseReponse;
import ca.vinaitsolution.pci.integration.api.mappeur.RepriseApiMappeur;
import ca.vinaitsolution.pci.integration.application.commande.ReprendreFichierEclosionsCommande;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.ReprendreFichierEclosionsGestionnaire;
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
 * Reprise des éclosions du système maison (ST-50, ADR 0050) : gabarit publié et reprise, sans type d'identifiant (une éclosion ne
 * désigne aucun patient) ; l'historique et les lignes rejetées sont ceux de toutes les natures ({@link RepriseController},
 * {@link RejetsRepriseController}).
 */
@RestController
@RequestMapping(RepriseEclosionsController.CHEMIN)
public class RepriseEclosionsController {

    public static final String CHEMIN = RepriseController.CHEMIN + "/eclosions";

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final ReprendreFichierEclosionsGestionnaire reprise;

    public RepriseEclosionsController(ContexteLocataire contexte, ContexteUtilisateur utilisateur,
                                      ReprendreFichierEclosionsGestionnaire reprise) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.reprise = reprise;
    }

    @GetMapping("/gabarit")
    public ResponseEntity<byte[]> gabaritEclosions() {
        return RepriseApiMappeur.gabarit(GabaritReprise.eclosions(), RepriseApiMappeur.GABARIT_ECLOSIONS);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepriseReponse reprendreEclosions(@RequestBody RepriseDemande demande) {
        return RepriseApiMappeur.reprise(reprise.traiter(new ReprendreFichierEclosionsCommande(contexte.locataireId(),
                RepriseApiMappeur.contenu(demande), RepriseApiMappeur.saisie(demande), utilisateur.acteur())));
    }
}
