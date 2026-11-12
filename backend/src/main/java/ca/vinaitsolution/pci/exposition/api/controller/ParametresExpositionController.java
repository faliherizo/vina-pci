package ca.vinaitsolution.pci.exposition.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.exposition.api.dto.CatalogueTypesDemande;
import ca.vinaitsolution.pci.exposition.api.dto.DenombrementsDemande;
import ca.vinaitsolution.pci.exposition.api.dto.ParametresExpositionReponse;
import ca.vinaitsolution.pci.exposition.api.mappeur.ExpositionMappeur;
import ca.vinaitsolution.pci.exposition.application.commande.DefinirDenombrementsCommande;
import ca.vinaitsolution.pci.exposition.application.commande.DesignerTypesExpositionCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DefinirDenombrementsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.DesignerTypesExpositionGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.LireParametresExpositionRequete;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.LireParametresExpositionGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Catalogue des types d'exposition et modes de dénombrement du tenant (ST-03 bis, règle 3, ADR 0005). */
@RestController
@RequestMapping("/api/v1/expositions/parametres")
public class ParametresExpositionController {

    private final ContexteLocataire contexte;
    private final LireParametresExpositionGestionnaire lecture;
    private final DesignerTypesExpositionGestionnaire designation;
    private final DefinirDenombrementsGestionnaire denombrements;

    public ParametresExpositionController(ContexteLocataire contexte, LireParametresExpositionGestionnaire lecture,
                                          DesignerTypesExpositionGestionnaire designation, DefinirDenombrementsGestionnaire denombrements) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
        this.denombrements = denombrements;
    }

    @GetMapping
    public ParametresExpositionReponse lire() {
        return ExpositionMappeur.parametres(lecture.traiter(new LireParametresExpositionRequete(contexte.locataireId())));
    }

    @PostMapping("/catalogue")
    public ResponseEntity<Void> designer(@RequestBody CatalogueTypesDemande demande) {
        designation.traiter(new DesignerTypesExpositionCommande(contexte.locataireId(), Optional.ofNullable(demande.catalogueTypesId())));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/denombrements")
    public ResponseEntity<Void> definir(@RequestBody DenombrementsDemande demande) {
        denombrements.traiter(new DefinirDenombrementsCommande(contexte.locataireId(), ExpositionMappeur.denombrements(demande.denombrements())));
        return ResponseEntity.noContent().build();
    }
}
