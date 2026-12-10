package ca.vinaitsolution.pci.soutien.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.commun.application.port.ContexteUtilisateur;
import ca.vinaitsolution.pci.soutien.api.dto.BilletReponse;
import ca.vinaitsolution.pci.soutien.api.mappeur.SoutienMappeur;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.LireCaptureDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireCaptureDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Billet de la personne connectée en détail, et sa capture (ST-68, CA-3) ; celui d'une autre personne est introuvable. */
@RestController
@RequestMapping("/api/v1/soutien/billets/{id}")
public class DetailBilletController {

    private final ContexteLocataire contexte;
    private final ContexteUtilisateur utilisateur;
    private final LireBilletDemandeurGestionnaire lire;
    private final LireCaptureDemandeurGestionnaire capture;

    public DetailBilletController(ContexteLocataire contexte, ContexteUtilisateur utilisateur, LireBilletDemandeurGestionnaire lire,
                                  LireCaptureDemandeurGestionnaire capture) {
        this.contexte = contexte;
        this.utilisateur = utilisateur;
        this.lire = lire;
        this.capture = capture;
    }

    @GetMapping
    public BilletReponse lire(@PathVariable UUID id) {
        return SoutienMappeur.billet(lire.traiter(new LireBilletDemandeurRequete(contexte.locataireId(), utilisateur.acteur(),
                new BilletId(id))));
    }

    @GetMapping("/capture")
    public ResponseEntity<byte[]> capture(@PathVariable UUID id) {
        return SoutienMappeur.capture(capture.traiter(new LireCaptureDemandeurRequete(contexte.locataireId(), utilisateur.acteur(),
                new BilletId(id))));
    }
}
