package ca.vinaitsolution.pci.organisation.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.organisation.api.dto.DesignationCatalogueClientelesDemande;
import ca.vinaitsolution.pci.organisation.api.dto.DesignationCatalogueTypesDemande;
import ca.vinaitsolution.pci.organisation.application.commande.DesignerCatalogueClientelesCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.DesignerCatalogueClientelesGestionnaire;
import ca.vinaitsolution.pci.organisation.api.dto.ParametresOrganisationReponse;
import ca.vinaitsolution.pci.organisation.api.mappeur.OrganisationMappeur;
import ca.vinaitsolution.pci.organisation.application.commande.DesignerCatalogueTypesCommande;
import ca.vinaitsolution.pci.organisation.application.commande.gestionnaire.DesignerCatalogueTypesGestionnaire;
import ca.vinaitsolution.pci.organisation.application.requete.LireParametresOrganisationRequete;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.LireParametresOrganisationGestionnaire;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Paramètres de structure du tenant : désignation des catalogues des types d'installation (MT-04, CA-7) et des clientèles (ST-36 b). */
@RestController
@RequestMapping("/api/v1/installations/parametres")
public class ParametresOrganisationController {

    private final ContexteLocataire contexte;
    private final LireParametresOrganisationGestionnaire lecture;
    private final DesignerCatalogueTypesGestionnaire designation;
    private final DesignerCatalogueClientelesGestionnaire clienteles;

    public ParametresOrganisationController(ContexteLocataire contexte, LireParametresOrganisationGestionnaire lecture,
                                            DesignerCatalogueTypesGestionnaire designation,
                                            DesignerCatalogueClientelesGestionnaire clienteles) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
        this.clienteles = clienteles;
    }

    @GetMapping
    public ParametresOrganisationReponse lire() {
        return OrganisationMappeur.parametres(lecture.traiter(new LireParametresOrganisationRequete(contexte.locataireId())));
    }

    @PostMapping
    public ResponseEntity<Void> designer(@RequestBody DesignationCatalogueTypesDemande demande) {
        designation.traiter(new DesignerCatalogueTypesCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueTypesInstallationId())));
        return ResponseEntity.noContent().build();
    }

    /** ST-36 b : désignation du catalogue des clientèles des unités. */
    @PostMapping("/clienteles")
    public ResponseEntity<Void> designerClienteles(@RequestBody DesignationCatalogueClientelesDemande demande) {
        clienteles.traiter(new DesignerCatalogueClientelesCommande(contexte.locataireId(),
                Optional.ofNullable(demande.catalogueClientelesId())));
        return ResponseEntity.noContent().build();
    }
}
