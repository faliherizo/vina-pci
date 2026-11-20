package ca.vinaitsolution.pci.configuration.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.configuration.api.dto.BlocAideReponse;
import ca.vinaitsolution.pci.configuration.api.dto.ComplementAideReponse;
import ca.vinaitsolution.pci.configuration.application.requete.LireComplementAideRequete;
import ca.vinaitsolution.pci.configuration.application.requete.ListerComplementsAideRequete;
import ca.vinaitsolution.pci.configuration.application.requete.gestionnaire.LireComplementAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.requete.gestionnaire.ListerComplementsAideGestionnaire;
import ca.vinaitsolution.pci.configuration.application.vue.BlocAideVue;
import ca.vinaitsolution.pci.configuration.application.vue.ComplementAideVue;
import ca.vinaitsolution.pci.configuration.domaine.exception.ComplementAideIntrouvable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Compléments d'aide par écran (MT-11, règle 8) : lecture pour toute session du tenant, liste pour l'administration. */
@RestController
@RequestMapping(ComplementAideController.CHEMIN)
public class ComplementAideController {

    static final String CHEMIN = "/api/v1/configuration/aides";

    private final ContexteLocataire contexte;
    private final LireComplementAideGestionnaire lecture;
    private final ListerComplementsAideGestionnaire liste;

    public ComplementAideController(ContexteLocataire contexte, LireComplementAideGestionnaire lecture, ListerComplementsAideGestionnaire liste) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.liste = liste;
    }

    @GetMapping
    public List<ComplementAideReponse> lister() {
        return liste.traiter(new ListerComplementsAideRequete(contexte.locataireId())).stream()
                .map(ComplementAideController::reponse).toList();
    }

    @GetMapping("/{cle}")
    public ComplementAideReponse lire(@PathVariable String cle) {
        return lecture.traiter(new LireComplementAideRequete(contexte.locataireId(), cle)).map(ComplementAideController::reponse)
                .orElseThrow(ComplementAideIntrouvable::new);
    }

    private static ComplementAideReponse reponse(ComplementAideVue vue) {
        return new ComplementAideReponse(vue.cle(), vue.blocs().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey,
                entree -> entree.getValue().stream().map(ComplementAideController::bloc).toList())));
    }

    private static BlocAideReponse bloc(BlocAideVue vue) {
        return new BlocAideReponse(vue.type(), vue.texte().orElse(null), vue.libelle().orElse(null), vue.adresse().orElse(null));
    }
}
