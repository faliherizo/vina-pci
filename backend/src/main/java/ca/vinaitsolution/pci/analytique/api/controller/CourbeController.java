package ca.vinaitsolution.pci.analytique.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.analytique.api.dto.CourbeDemande;
import ca.vinaitsolution.pci.analytique.api.dto.CourbeReponse;
import ca.vinaitsolution.pci.analytique.api.mappeur.AnalytiqueMappeur;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerCourbeRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.CalculerCourbeGestionnaire;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Courbe épidémique d'un programme et ventilation par installation de la portée (ST-08, CA-4). */
@RestController
public class CourbeController {

    private final ContexteLocataire contexte;
    private final CalculerCourbeGestionnaire courbe;

    public CourbeController(ContexteLocataire contexte, CalculerCourbeGestionnaire courbe) {
        this.contexte = contexte;
        this.courbe = courbe;
    }

    @GetMapping("/api/v1/analytique/courbe")
    public CourbeReponse calculer(@ParameterObject @ModelAttribute CourbeDemande demande) {
        return courbe.traiter(new CalculerCourbeRequete(contexte.locataireId(), Optional.ofNullable(demande.programmeId()),
                Optional.ofNullable(demande.installationId()), Optional.ofNullable(demande.debut()), Optional.ofNullable(demande.fin()),
                Optional.ofNullable(demande.granularite())))
                .map(AnalytiqueMappeur::courbe).orElseThrow();
    }
}
