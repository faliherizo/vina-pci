package ca.vinaitsolution.pci.locataire.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.api.dto.LocataireModuleReponse;
import ca.vinaitsolution.pci.locataire.api.dto.ModuleConnuReponse;
import ca.vinaitsolution.pci.locataire.api.mappeur.SynthesePlateformeMappeur;
import ca.vinaitsolution.pci.locataire.application.requete.ListerLocatairesDuModuleRequete;
import ca.vinaitsolution.pci.locataire.application.requete.ListerModulesConnusRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerLocatairesDuModuleGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerModulesConnusGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catalogue des modules de la plateforme, pour composer une offre (MT-10 b) ; tenants vus depuis un module (ST-65, CA-3). */
@RestController
@RequestMapping(ModulesPlateformeController.CHEMIN)
public class ModulesPlateformeController {

    static final String CHEMIN = "/api/v1/plateforme/modules";

    private final ListerModulesConnusGestionnaire liste;
    private final ListerLocatairesDuModuleGestionnaire locataires;

    public ModulesPlateformeController(ListerModulesConnusGestionnaire liste, ListerLocatairesDuModuleGestionnaire locataires) {
        this.liste = liste;
        this.locataires = locataires;
    }

    @GetMapping
    public List<ModuleConnuReponse> lister() {
        return liste.traiter(new ListerModulesConnusRequete()).stream()
                .map(vue -> new ModuleConnuReponse(vue.code(), vue.estSocle(), vue.dependances())).toList();
    }

    @GetMapping("/{code}/locataires")
    public PageReponse<LocataireModuleReponse> locataires(@PathVariable String code, @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return SynthesePlateformeMappeur.page(locataires.traiter(new ListerLocatairesDuModuleRequete(code, new Pagination(page, taille))));
    }
}
