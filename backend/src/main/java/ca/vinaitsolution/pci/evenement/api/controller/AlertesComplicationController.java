package ca.vinaitsolution.pci.evenement.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.evenement.api.dto.AlertesComplicationDemande;
import ca.vinaitsolution.pci.evenement.api.dto.AlertesComplicationReponse;
import ca.vinaitsolution.pci.evenement.application.commande.DesignerAlertesComplicationCommande;
import ca.vinaitsolution.pci.evenement.application.commande.gestionnaire.DesignerAlertesComplicationGestionnaire;
import ca.vinaitsolution.pci.evenement.application.requete.LireAlertesComplicationRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.LireAlertesComplicationGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Formulaires d'événement dont la saisie déclenche une alerte de complication (ST-23, ADR 0035). */
@RestController
@RequestMapping("/api/v1/evenements/alertes")
public class AlertesComplicationController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final LireAlertesComplicationGestionnaire lecture;
    private final DesignerAlertesComplicationGestionnaire designation;

    public AlertesComplicationController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, LireAlertesComplicationGestionnaire lecture,
                                         DesignerAlertesComplicationGestionnaire designation) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.lecture = lecture;
        this.designation = designation;
    }

    @GetMapping
    public AlertesComplicationReponse lire() {
        return lecture.traiter(new LireAlertesComplicationRequete(contexte.locataireId()))
                .map(vue -> new AlertesComplicationReponse(vue.formulaires().stream().map(formulaire -> new AlertesComplicationReponse
                        .FormulaireReponse(formulaire.id(), formulaire.code(), formulaire.libelles(), formulaire.estDesigne())).toList()))
                .orElseThrow();
    }

    @PostMapping
    public ResponseEntity<Void> designer(@RequestBody AlertesComplicationDemande demande) {
        List<UUID> formulaires = Objects.requireNonNullElse(demande.formulaires(), List.<UUID>of()).stream().filter(Objects::nonNull).toList();
        designation.traiter(new DesignerAlertesComplicationCommande(contexte.locataireId(), formulaires, utilisateur.acteur()));
        return ResponseEntity.noContent().build();
    }
}
