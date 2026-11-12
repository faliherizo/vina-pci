package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.analytique.api.dto.ParametresAnalytiqueReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.LireParametresAnalytiqueRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireParametresAnalytiqueGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Valeurs proposées aux formules (ST-08, règle 5). */
@RestController
public class ParametresAnalytiqueController {

    private final ContexteLocataire contexte;
    private final LireParametresAnalytiqueGestionnaire lecture;

    public ParametresAnalytiqueController(ContexteLocataire contexte, LireParametresAnalytiqueGestionnaire lecture) {
        this.contexte = contexte;
        this.lecture = lecture;
    }

    @GetMapping("/api/v1/analytique/parametres")
    public ParametresAnalytiqueReponse lire() {
        return AnalytiqueMappeur.parametres(lecture.traiter(new LireParametresAnalytiqueRequete(contexte.locataireId())));
    }
}
