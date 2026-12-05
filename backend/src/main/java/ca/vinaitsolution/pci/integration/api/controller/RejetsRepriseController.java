package ca.vinaitsolution.pci.integration.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.integration.api.dto.LigneRejeteeReponse;
import ca.vinaitsolution.pci.integration.api.mappeur.RepriseApiMappeur;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.requete.gestionnaire.ListerRejetsRepriseGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Lignes rejetées d'une reprise du système maison, par numéro (ST-47, CA-5) ; une reprise d'un autre tenant est introuvable. */
@RestController
public class RejetsRepriseController {

    private final ContexteLocataire contexte;
    private final ListerRejetsRepriseGestionnaire rejets;

    public RejetsRepriseController(ContexteLocataire contexte, ListerRejetsRepriseGestionnaire rejets) {
        this.contexte = contexte;
        this.rejets = rejets;
    }

    @GetMapping(RepriseController.CHEMIN + "/{reprise}/rejets")
    public PageReponse<LigneRejeteeReponse> lister(@PathVariable UUID reprise, @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return RepriseApiMappeur.rejets(rejets.traiter(new ListerRejetsRepriseRequete(contexte.locataireId(), reprise,
                new Pagination(page, taille))));
    }
}
