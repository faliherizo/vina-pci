package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.soutien.api.mappeur.SoutienMappeur;
import ca.vinaitsolution.pci.soutien.application.commande.ConsulterCaptureCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ConsulterCaptureGestionnaire;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Capture d'un billet lue par le soutien de l'éditeur (ADR 0060) : chaque lecture est consignée, visible du demandeur. */
@RestController
public class CaptureBilletPlateformeController {

    private final ContexteUtilisateur utilisateur;
    private final ConsulterCaptureGestionnaire consulter;

    public CaptureBilletPlateformeController(ContexteUtilisateur utilisateur, ConsulterCaptureGestionnaire consulter) {
        this.utilisateur = utilisateur;
        this.consulter = consulter;
    }

    @GetMapping("/api/v1/plateforme/billets/{id}/capture")
    public ResponseEntity<byte[]> capture(@PathVariable UUID id) {
        return SoutienMappeur.capture(consulter.traiter(new ConsulterCaptureCommande(new BilletId(id), utilisateur.acteur())));
    }
}
