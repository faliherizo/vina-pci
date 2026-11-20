package ca.vinaitsolution.pci.retention.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.retention.api.dto.PurgeReponse;
import ca.vinaitsolution.pci.retention.application.requete.ListerPurgesRequete;
import ca.vinaitsolution.pci.retention.application.requete.gestionnaire.ListerPurgesGestionnaire;
import ca.vinaitsolution.pci.retention.application.vue.PurgeVue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Registre des opérations de conservation du tenant, de la plus récente à la plus ancienne (MT-08 b et c, règle 3). */
@RestController
@RequestMapping("/api/v1/retention/purges")
public class PurgeController {

    private final ContexteLocataire contexte;
    private final ListerPurgesGestionnaire liste;

    public PurgeController(ContexteLocataire contexte, ListerPurgesGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping
    public PageReponse<PurgeReponse> lister(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int taille) {
        Page<PurgeVue> lues = liste.traiter(new ListerPurgesRequete(contexte.locataireId(), new Pagination(page, taille)));
        return new PageReponse<>(lues.elements().stream().map(vue -> new PurgeReponse(vue.id(), vue.cible().categorie(), vue.cible().famille(),
                vue.cible().operation(), vue.avant(), vue.detruites(), vue.executeeLe(), vue.acteur())).toList(), lues.page(), lues.taille(),
                lues.total(), lues.totalPages());
    }
}
