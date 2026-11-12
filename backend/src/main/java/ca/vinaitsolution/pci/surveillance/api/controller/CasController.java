package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.CasReponse;
import ca.vinaitsolution.pci.surveillance.api.mappeur.SurveillanceMappeur;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerCasRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerCasGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Cas candidats dans la portée de l'utilisateur (ST-03, CA-6) ; la validation relève de ST-02. */
@RestController
public class CasController {

    private final ContexteLocataire contexte;
    private final ListerCasGestionnaire liste;

    public CasController(ContexteLocataire contexte, ListerCasGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping("/api/v1/surveillance/cas")
    public PageReponse<CasReponse> lister(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return SurveillanceMappeur.cas(liste.traiter(new ListerCasRequete(contexte.locataireId(), new Pagination(page, taille))));
    }
}
