package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.DesignationSurveillanceDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.ParametresSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.mappeur.SurveillanceMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerParametresSurveillanceCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerParametresSurveillanceGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireParametresSurveillanceRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireParametresSurveillanceGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Paramètres de surveillance du tenant : catalogue des programmes et valeurs proposées aux critères (ST-03). */
@RestController
@RequestMapping("/api/v1/surveillance/parametres")
public class ParametresSurveillanceController {

    private final ContexteLocataire contexte;
    private final LireParametresSurveillanceGestionnaire lecture;
    private final DesignerParametresSurveillanceGestionnaire designation;

    public ParametresSurveillanceController(ContexteLocataire contexte, LireParametresSurveillanceGestionnaire lecture,
                                            DesignerParametresSurveillanceGestionnaire designation) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
    }

    @GetMapping
    public ParametresSurveillanceReponse lire() {
        return SurveillanceMappeur.parametres(lecture.traiter(new LireParametresSurveillanceRequete(contexte.locataireId())));
    }

    @PostMapping
    public ResponseEntity<Void> designer(@RequestBody DesignationSurveillanceDemande demande) {
        designation.traiter(new DesignerParametresSurveillanceCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueProgrammesId())));
        return ResponseEntity.noContent().build();
    }
}
