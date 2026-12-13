package ca.vinaitsolution.pci.transmission.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.transmission.api.dto.DesignationDemande;
import ca.vinaitsolution.pci.transmission.api.dto.DesignationReponse;
import ca.vinaitsolution.pci.transmission.application.commande.DefinirDesignationCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.LireDesignationRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.LireDesignationGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/** Déclencheur des transmissions du tenant (ST-07 a, règle 1) : état de décision et programmes déclarables. */
@RestController
@RequestMapping("/api/v1/transmissions/designation")
public class DesignationTransmissionController {

    private final ContexteLocataire contexte;
    private final LireDesignationGestionnaire lecture;
    private final DefinirDesignationGestionnaire definition;

    public DesignationTransmissionController(ContexteLocataire contexte, LireDesignationGestionnaire lecture, DefinirDesignationGestionnaire definition) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.definition = definition;
    }

    @GetMapping
    public DesignationReponse lire() {
        return lecture.traiter(new LireDesignationRequete(contexte.locataireId())).map(vue -> new DesignationReponse(vue.etatDeclencheur().orElse(null),
                vue.programmes(), vue.portagesVersAdmission(), vue.declarationsManuelles())).orElseThrow();
    }

    @PostMapping
    public ResponseEntity<Void> definir(@RequestBody DesignationDemande demande) {
        definition.traiter(new DefinirDesignationCommande(contexte.locataireId(), demande.etatDeclencheur(),
                Objects.requireNonNullElse(demande.programmes(), List.of()), Boolean.TRUE.equals(demande.portagesVersAdmission()),
                Boolean.TRUE.equals(demande.declarationsManuelles())));
        return ResponseEntity.noContent().build();
    }
}
