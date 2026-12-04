package ca.vinaitsolution.pci.locataire.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.locataire.api.dto.ArretEnVigueurReponse;
import ca.vinaitsolution.pci.locataire.api.mappeur.AvisArretApiMappeur;
import ca.vinaitsolution.pci.locataire.application.requete.LireArretsEnVigueurRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireArretsEnVigueurGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Bandeau d'arrêt planifié (ST-41, règle 5) : arrêts annoncés au tenant de la session, quelles que soient ses permissions. */
@RestController
public class ArretsPlanifiesController {

    static final String CHEMIN = "/api/v1/arrets-planifies";

    private final ContexteLocataire contexte;
    private final LireArretsEnVigueurGestionnaire lecture;

    public ArretsPlanifiesController(ContexteLocataire contexte, LireArretsEnVigueurGestionnaire lecture) {
        this.contexte = contexte;
        this.lecture = lecture;
    }

    @GetMapping(CHEMIN)
    public List<ArretEnVigueurReponse> lire() {
        return lecture.traiter(new LireArretsEnVigueurRequete(contexte.locataireId())).stream().map(AvisArretApiMappeur::reponse).toList();
    }
}
