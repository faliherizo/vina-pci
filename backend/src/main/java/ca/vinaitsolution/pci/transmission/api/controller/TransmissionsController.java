package ca.vinaitsolution.pci.transmission.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.transmission.api.dto.TransmissionReponse;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** File des transmissions du tenant, de la plus récente à la plus ancienne (ST-07 a, règle 4). */
@RestController
@RequestMapping("/api/v1/transmissions")
public class TransmissionsController {

    private final ContexteLocataire contexte;
    private final ListerTransmissionsGestionnaire liste;

    public TransmissionsController(ContexteLocataire contexte, ListerTransmissionsGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping
    public PageReponse<TransmissionReponse> lister(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int taille) {
        Page<TransmissionVue> lues = liste.traiter(new ListerTransmissionsRequete(contexte.locataireId(), new Pagination(page, taille)));
        return new PageReponse<>(lues.elements().stream().map(TransmissionsController::reponse).toList(), lues.page(), lues.taille(), lues.total(),
                lues.totalPages());
    }

    private static TransmissionReponse reponse(TransmissionVue vue) {
        return new TransmissionReponse(vue.id(), vue.destination(), vue.objet().nature(), vue.objet().id(), vue.etat().statut(),
                vue.etat().tentatives(), vue.etat().prochainEssai(), vue.etat().motif().orElse(null), vue.prepareeLe());
    }
}
