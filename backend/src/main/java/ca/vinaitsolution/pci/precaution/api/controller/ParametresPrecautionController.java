package ca.vinaitsolution.pci.precaution.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.precaution.api.dto.DesignationPrecautionDemande;
import ca.vinaitsolution.pci.precaution.api.dto.ParametresPrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.mappeur.PrecautionMappeur;
import ca.vinaitsolution.pci.precaution.application.commande.DesignerParametresPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DesignerParametresPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.LireParametresPrecautionRequete;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.LireParametresPrecautionGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Paramètres des précautions du tenant : catalogues désignés et leurs valeurs (ST-04, CA-7). */
@RestController
@RequestMapping("/api/v1/precaution/parametres")
public class ParametresPrecautionController {

    private final ContexteLocataire contexte;
    private final LireParametresPrecautionGestionnaire lecture;
    private final DesignerParametresPrecautionGestionnaire designation;

    public ParametresPrecautionController(ContexteLocataire contexte, LireParametresPrecautionGestionnaire lecture,
                                          DesignerParametresPrecautionGestionnaire designation) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
    }

    @GetMapping
    public ParametresPrecautionReponse lire() {
        return PrecautionMappeur.parametres(lecture.traiter(new LireParametresPrecautionRequete(contexte.locataireId())));
    }

    @PostMapping
    public ResponseEntity<Void> designer(@RequestBody DesignationPrecautionDemande demande) {
        designation.traiter(new DesignerParametresPrecautionCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueTypesId()), Optional.ofNullable(demande.catalogueMotifsId()),
                Optional.ofNullable(demande.catalogueMotifsLeveeId())));
        return ResponseEntity.noContent().build();
    }
}
