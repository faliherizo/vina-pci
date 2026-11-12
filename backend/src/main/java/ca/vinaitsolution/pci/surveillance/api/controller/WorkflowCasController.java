package ca.vinaitsolution.pci.surveillance.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.surveillance.api.dto.CataloguesWorkflowDemande;
import ca.vinaitsolution.pci.surveillance.api.dto.ReglesWorkflowDemande;
import ca.vinaitsolution.pci.surveillance.api.mappeur.CasMappeur;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirReglesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerCataloguesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirReglesWorkflowGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerCataloguesWorkflowGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Workflow minimal des cas (ST-02, règle 6, CA-7) : catalogues désignés, puis état initial et transitions. */
@RestController
@RequestMapping("/api/v1/surveillance/parametres/workflow")
public class WorkflowCasController {

    private final ContexteLocataire contexte;
    private final DesignerCataloguesWorkflowGestionnaire designation;
    private final DefinirReglesWorkflowGestionnaire regles;

    public WorkflowCasController(ContexteLocataire contexte, DesignerCataloguesWorkflowGestionnaire designation,
                                 DefinirReglesWorkflowGestionnaire regles) {
        this.contexte = contexte;
        this.designation = designation;
        this.regles = regles;
    }

    @PostMapping("/catalogues")
    public ResponseEntity<Void> designer(@RequestBody CataloguesWorkflowDemande demande) {
        designation.traiter(new DesignerCataloguesWorkflowCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueEtatsId()), Optional.ofNullable(demande.catalogueMotifsId())));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/regles")
    public ResponseEntity<Void> definir(@RequestBody ReglesWorkflowDemande demande) {
        regles.traiter(new DefinirReglesWorkflowCommande(contexte.locataireId(), Optional.ofNullable(demande.etatInitialId()),
                CasMappeur.transitions(demande)));
        return ResponseEntity.noContent().build();
    }
}
