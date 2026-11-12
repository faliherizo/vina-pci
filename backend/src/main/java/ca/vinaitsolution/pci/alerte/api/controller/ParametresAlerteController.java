package ca.vinaitsolution.pci.alerte.api.controller;

import ca.vinaitsolution.pci.alerte.api.dto.DesignationAlerteDemande;
import ca.vinaitsolution.pci.alerte.api.dto.ParametresAlerteReponse;
import ca.vinaitsolution.pci.alerte.api.mappeur.AlerteMappeur;
import ca.vinaitsolution.pci.alerte.application.commande.DesignerParametresAlerteCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DesignerParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.LireParametresAlerteRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.LireParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Catalogues des agents et des motifs de fin désignés par le tenant (ST-05, ADR 0005). */
@RestController
@RequestMapping("/api/v1/alertes/parametres")
public class ParametresAlerteController {

    private final ContexteLocataire contexte;
    private final LireParametresAlerteGestionnaire lecture;
    private final DesignerParametresAlerteGestionnaire designation;

    public ParametresAlerteController(ContexteLocataire contexte, LireParametresAlerteGestionnaire lecture,
                                      DesignerParametresAlerteGestionnaire designation) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
    }

    @GetMapping
    public ParametresAlerteReponse lire() {
        return AlerteMappeur.parametres(lecture.traiter(new LireParametresAlerteRequete(contexte.locataireId())));
    }

    @PostMapping
    public ResponseEntity<Void> designer(@RequestBody DesignationAlerteDemande demande) {
        designation.traiter(new DesignerParametresAlerteCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueAgentsId()), Optional.ofNullable(demande.catalogueMotifsFinId())));
        return ResponseEntity.noContent().build();
    }
}
