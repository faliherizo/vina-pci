package ca.vinaitsolution.pci.eclosion.api.controller;

import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.eclosion.api.dto.CataloguesEclosionDemande;
import ca.vinaitsolution.pci.eclosion.api.dto.ParametresEclosionReponse;
import ca.vinaitsolution.pci.eclosion.api.dto.ReglesSignalDemande;
import ca.vinaitsolution.pci.eclosion.api.mappeur.EclosionMappeur;
import ca.vinaitsolution.pci.eclosion.application.commande.DefinirReglesSignalCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.DesignerParametresEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DefinirReglesSignalGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DesignerParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.LireParametresEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.vue.CataloguesEclosionVue;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/** Catalogues désignés et règles de signal du tenant (ST-06, ADR 0005). */
@RestController
@RequestMapping(EclosionController.CHEMIN + "/parametres")
public class ParametresEclosionController {

    private final ContexteLocataire contexte;
    private final LireParametresEclosionGestionnaire lecture;
    private final DesignerParametresEclosionGestionnaire designation;
    private final DefinirReglesSignalGestionnaire regles;

    public ParametresEclosionController(ContexteLocataire contexte, LireParametresEclosionGestionnaire lecture,
                                        DesignerParametresEclosionGestionnaire designation, DefinirReglesSignalGestionnaire regles) {
        this.contexte = contexte;
        this.lecture = lecture;
        this.designation = designation;
        this.regles = regles;
    }

    @GetMapping
    public ParametresEclosionReponse lire() {
        return EclosionMappeur.parametres(lecture.traiter(new LireParametresEclosionRequete(contexte.locataireId())));
    }

    @PostMapping("/catalogues")
    public ResponseEntity<Void> designer(@RequestBody CataloguesEclosionDemande demande) {
        designation.traiter(new DesignerParametresEclosionCommande(contexte.locataireId(), new CataloguesEclosionVue(
                Optional.ofNullable(demande.catalogueCategoriesId()), Optional.ofNullable(demande.catalogueAgentsId()),
                Optional.ofNullable(demande.catalogueMesuresId()), Optional.ofNullable(demande.catalogueProgrammesId()))));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/signaux")
    public ResponseEntity<Void> definir(@RequestBody ReglesSignalDemande demande) {
        regles.traiter(new DefinirReglesSignalCommande(contexte.locataireId(), EclosionMappeur.regles(demande.regles())));
        return ResponseEntity.noContent().build();
    }
}
