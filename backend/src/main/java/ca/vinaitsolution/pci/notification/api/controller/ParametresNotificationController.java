package ca.vinaitsolution.pci.notification.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.notification.api.dto.ParametresNotificationDemande;
import ca.vinaitsolution.pci.notification.api.dto.ParametresNotificationReponse;
import ca.vinaitsolution.pci.notification.application.commande.DefinirParametresNotificationCommande;
import ca.vinaitsolution.pci.notification.application.commande.gestionnaire.DefinirParametresNotificationGestionnaire;
import ca.vinaitsolution.pci.notification.application.requete.LireParametresNotificationRequete;
import ca.vinaitsolution.pci.notification.application.requete.gestionnaire.LireParametresNotificationGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Paramètres des notifications du tenant (ST-32, R-5) : canal courriel actif ou non. */
@RestController
@RequestMapping("/api/v1/notifications/parametres")
public class ParametresNotificationController {

    private final ContexteLocataire contexte;
    private final LireParametresNotificationGestionnaire lecture;
    private final DefinirParametresNotificationGestionnaire definition;

    public ParametresNotificationController(ContexteLocataire contexte, LireParametresNotificationGestionnaire lecture,
                                            DefinirParametresNotificationGestionnaire definition) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.definition = definition;
    }

    @GetMapping
    public ParametresNotificationReponse lire() {
        return new ParametresNotificationReponse(lecture.traiter(new LireParametresNotificationRequete(contexte.locataireId()))
                .orElseThrow().estCourrielActif());
    }

    @PostMapping
    public ResponseEntity<Void> definir(@RequestBody ParametresNotificationDemande demande) {
        if (demande.courrielActif() == null) {
            throw ValidationEchouee.surLeChamp("courrielActif", "commun.validation.requis");
        }
        definition.traiter(new DefinirParametresNotificationCommande(contexte.locataireId(), demande.courrielActif()));
        return ResponseEntity.noContent().build();
    }
}
