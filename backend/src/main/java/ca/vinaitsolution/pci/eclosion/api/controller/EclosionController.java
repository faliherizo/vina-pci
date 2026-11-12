package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.eclosion.api.dto.EclosionDetailReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.EclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.mappeur.EclosionMappeur;
import ca.vinaitsolution.pci.eclosion.application.requete.LireEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerEclosionsRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerEclosionsGestionnaire;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Registre et fiche des éclosions (ST-06). */
@RestController
@RequestMapping(EclosionController.CHEMIN)
public class EclosionController {

    public static final String CHEMIN = "/api/v1/eclosions";

    private final ContexteLocataire contexte;
    private final ListerEclosionsGestionnaire registre;
    private final LireEclosionGestionnaire fiche;

    public EclosionController(ContexteLocataire contexte, ListerEclosionsGestionnaire registre, LireEclosionGestionnaire fiche) {
        this.contexte = contexte;
        this.registre = registre;
        this.fiche = fiche;
    }

    @GetMapping
    public PageReponse<EclosionReponse> lister(@RequestParam(defaultValue = "false") boolean ouvertes,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return EclosionMappeur.eclosions(registre.traiter(new ListerEclosionsRequete(contexte.locataireId(), ouvertes,
                new Pagination(page, taille))));
    }

    @GetMapping("/{id}")
    public EclosionDetailReponse lire(@PathVariable UUID id) {
        return fiche.traiter(new LireEclosionRequete(contexte.locataireId(), id)).map(EclosionMappeur::detail)
                .orElseThrow(EclosionIntrouvable::new);
    }
}
