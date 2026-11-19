package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.CasDetailReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.CasReponse;
import ca.vinaitsolution.pci.surveillance.api.mappeur.CasMappeur;
import ca.vinaitsolution.pci.surveillance.application.requete.LireCasRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerCasRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.ListerCasGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

/** Registre des cas dans la portée de l'utilisateur, filtrable par patient, et détail d'un cas avec ses décisions (ST-02). */
@RestController
@RequestMapping(CasController.CHEMIN)
public class CasController {

    static final String CHEMIN = "/api/v1/surveillance/cas";

    private final ContexteLocataire contexte;
    private final ListerCasGestionnaire liste;
    private final LireCasGestionnaire lecture;

    public CasController(ContexteLocataire contexte, ListerCasGestionnaire liste, LireCasGestionnaire lecture) {
        this.contexte = contexte;
        this.liste = liste;
        this.lecture = lecture;
    }

    @GetMapping
    public PageReponse<CasReponse> lister(@RequestParam(required = false) UUID patientId,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille,
                                          @RequestParam(required = false) String acquisition) {
        return CasMappeur.page(liste.traiter(new ListerCasRequete(contexte.locataireId(), Optional.ofNullable(patientId),
                new Pagination(page, taille), Optional.ofNullable(acquisition))));
    }

    @GetMapping("/{id}")
    public CasDetailReponse lire(@PathVariable UUID id) {
        return CasMappeur.detail(lecture.traiter(new LireCasRequete(contexte.locataireId(), id)));
    }
}
