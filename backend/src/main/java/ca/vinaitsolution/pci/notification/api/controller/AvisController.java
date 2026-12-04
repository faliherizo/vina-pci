package ca.vinaitsolution.pci.notification.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.notification.api.dto.AvisNonLusReponse;
import ca.vinaitsolution.pci.notification.api.dto.AvisReponse;
import ca.vinaitsolution.pci.notification.application.requete.CompterAvisNonLusRequete;
import ca.vinaitsolution.pci.notification.application.requete.ListerAvisRequete;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.ListerAvisGestionnaire;
import ca.vinaitsolution.pci.notification.application.vue.AvisVue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Avis dans l'application de l'utilisateur connecté (ST-32) : liste et compteur de non lus. */
@RestController
@RequestMapping(AvisController.CHEMIN)
public class AvisController {

    static final String CHEMIN = "/api/v1/notifications/avis";

    private final ContexteLocataire locataire;
    private final ContexteUtilisateur utilisateur;
    private final ListerAvisGestionnaire liste;

    public AvisController(ContexteLocataire locataire, ContexteUtilisateur utilisateur, ListerAvisGestionnaire liste) {
        this.locataire = locataire;
        this.utilisateur = utilisateur;
        this.liste = liste;
    }

    @GetMapping
    public PageReponse<AvisReponse> lister(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int taille) {
        Page<AvisVue> lus = liste.traiter(new ListerAvisRequete(locataire.locataireId(), utilisateur.acteur(), new Pagination(page, taille)));
        return new PageReponse<>(lus.elements().stream().map(AvisController::reponse).toList(), lus.page(), lus.taille(), lus.total(),
                lus.totalPages());
    }

    @GetMapping("/non-lus")
    public AvisNonLusReponse nonLus() {
        return new AvisNonLusReponse(liste.compter(new CompterAvisNonLusRequete(locataire.locataireId(), utilisateur.acteur())).orElseThrow());
    }

    private static AvisReponse reponse(AvisVue vue) {
        return new AvisReponse(vue.id(), vue.type(), vue.chemin(), vue.emisLe(), vue.estLu());
    }
}
