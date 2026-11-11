package ca.vinaitsolution.pci.precaution.api.controller;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.ContexteLocataire;
import ca.vinaitsolution.pci.precaution.api.dto.IdentifiantPrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.dto.LeveePrecautionDemande;
import ca.vinaitsolution.pci.precaution.api.dto.NouvellePrecautionDemande;
import ca.vinaitsolution.pci.precaution.api.dto.PrecautionReponse;
import ca.vinaitsolution.pci.precaution.api.mappeur.PrecautionMappeur;
import ca.vinaitsolution.pci.precaution.application.commande.DeclarerPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.LeverPrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.DeclarerPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.LeverPrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.requete.ListerPrecautionsRequete;
import ca.vinaitsolution.pci.precaution.application.requete.gestionnaire.ListerPrecautionsGestionnaire;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

/** Précautions d'un patient (ST-04) : liste paginée dans la portée, déclaration, levée. */
@RestController
@RequestMapping("/api/v1/patients/{id}/precautions")
public class PrecautionController {

    private final ContexteLocataire contexte;
    private final ListerPrecautionsGestionnaire liste;
    private final DeclarerPrecautionGestionnaire declaration;
    private final LeverPrecautionGestionnaire levee;

    public PrecautionController(ContexteLocataire contexte, ListerPrecautionsGestionnaire liste,
                                DeclarerPrecautionGestionnaire declaration, LeverPrecautionGestionnaire levee) {
        this.contexte = contexte;
        this.liste = liste;
        this.declaration = declaration;
        this.levee = levee;
    }

    @GetMapping
    public PageReponse<PrecautionReponse> lister(@PathVariable("id") UUID patient, @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "" + Pagination.TAILLE_PAR_DEFAUT) int taille) {
        return PrecautionMappeur.precautions(liste.traiter(new ListerPrecautionsRequete(contexte.locataireId(), patient,
                new Pagination(page, taille))));
    }

    @PostMapping
    public ResponseEntity<IdentifiantPrecautionReponse> declarer(@PathVariable("id") UUID patient,
                                                                 @RequestBody NouvellePrecautionDemande demande) {
        PrecautionId cree = declaration.traiter(new DeclarerPrecautionCommande(contexte.locataireId(), patient,
                new DeclarerPrecautionCommande.Saisie(Optional.ofNullable(demande.installationId()),
                        Optional.ofNullable(demande.typeId()), Optional.ofNullable(demande.motifId()),
                        Optional.ofNullable(demande.debut()))));
        return ResponseEntity.created(URI.create("/api/v1/patients/" + patient + "/precautions/" + cree.valeur()))
                .body(new IdentifiantPrecautionReponse(cree.valeur()));
    }

    @PostMapping("/{precautionId}/levee")
    public ResponseEntity<Void> lever(@PathVariable("id") UUID patient, @PathVariable UUID precautionId,
                                      @RequestBody LeveePrecautionDemande demande) {
        levee.traiter(new LeverPrecautionCommande(contexte.locataireId(), patient, precautionId,
                new LeverPrecautionCommande.Saisie(Optional.ofNullable(demande.fin()), Optional.ofNullable(demande.motifLevee()))));
        return ResponseEntity.noContent().build();
    }
}
