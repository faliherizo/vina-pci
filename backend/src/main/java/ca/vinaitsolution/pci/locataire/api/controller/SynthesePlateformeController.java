package ca.vinaitsolution.pci.locataire.api.controller;

import ca.vinaitsolution.pci.locataire.api.dto.SynthesePlateformeReponse;
import ca.vinaitsolution.pci.locataire.api.mappeur.SynthesePlateformeMappeur;
import ca.vinaitsolution.pci.locataire.application.requete.LireSynthesePlateformeRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireSynthesePlateformeGestionnaire;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Vue d'ensemble de la console de la plateforme (ST-65, CA-1) : tenants par statut, adoption des modules. */
@RestController
@RequestMapping(SynthesePlateformeController.CHEMIN)
public class SynthesePlateformeController {

    static final String CHEMIN = "/api/v1/plateforme/synthese";

    private final LireSynthesePlateformeGestionnaire lecture;

    public SynthesePlateformeController(LireSynthesePlateformeGestionnaire lecture) {
        this.lecture = lecture;
    }

    @GetMapping
    public SynthesePlateformeReponse lire() {
        return SynthesePlateformeMappeur.reponse(lecture.traiter(new LireSynthesePlateformeRequete()));
    }
}
