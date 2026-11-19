package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.SeuilNosocomialDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.SeuilNosocomialReponse;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirSeuilNosocomialCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirSeuilNosocomialGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireSeuilNosocomialRequete;
import ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire.LireSeuilNosocomialGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Seuil d'acquisition nosocomiale du tenant (ST-17, règle 4). */
@RestController
@RequestMapping("/api/v1/surveillance/parametres/acquisition")
public class AcquisitionController {

    private final ContexteLocataire contexte;
    private final LireSeuilNosocomialGestionnaire lecture;
    private final DefinirSeuilNosocomialGestionnaire definition;

    public AcquisitionController(ContexteLocataire contexte, LireSeuilNosocomialGestionnaire lecture,
                                 DefinirSeuilNosocomialGestionnaire definition) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.definition = definition;
    }

    @GetMapping
    public SeuilNosocomialReponse lire() {
        return new SeuilNosocomialReponse(lecture.traiter(new LireSeuilNosocomialRequete(contexte.locataireId())).orElse(null));
    }

    @PostMapping
    public ResponseEntity<Void> definir(@RequestBody SeuilNosocomialDemande demande) {
        definition.traiter(new DefinirSeuilNosocomialCommande(contexte.locataireId(), Optional.ofNullable(demande.seuilHeures())));
        return ResponseEntity.noContent().build();
    }
}
