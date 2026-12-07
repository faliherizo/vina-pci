package ca.vinaitsolution.pci.parcours.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.parcours.api.dto.RendezVousAttenduReponse;
import ca.vinaitsolution.pci.parcours.application.requete.ListerRendezVousAttendusRequete;
import ca.vinaitsolution.pci.parcours.application.requete.gestionnaire.ListerRendezVousAttendusGestionnaire;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Porteurs attendus en clinique (ST-51, UI-92) : rendez-vous signalés à venir, par date-heure, paginés. */
@RestController
@RequestMapping("/api/v1/parcours/rendez-vous-attendus")
public class RendezVousAttendusController {

    private final ContexteLocataire contexte;
    private final ListerRendezVousAttendusGestionnaire liste;

    public RendezVousAttendusController(ContexteLocataire contexte, ListerRendezVousAttendusGestionnaire liste) {
        this.contexte = contexte;
        this.liste = liste;
    }

    @GetMapping
    public PageReponse<RendezVousAttenduReponse> lister(@RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        Page<RendezVousAttenduVue> resultat = liste.traiter(new ListerRendezVousAttendusRequete(contexte.locataireId(),
                new Pagination(page, taille)));
        return new PageReponse<>(resultat.elements().stream().map(RendezVousAttendusController::reponse).toList(), resultat.page(),
                resultat.taille(), resultat.total(), resultat.totalPages());
    }

    private static RendezVousAttenduReponse reponse(RendezVousAttenduVue vue) {
        return new RendezVousAttenduReponse(vue.id(), vue.patientId(), vue.installationId(), vue.debut(), vue.clinique().orElse(null));
    }
}
